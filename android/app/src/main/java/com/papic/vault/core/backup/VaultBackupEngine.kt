package com.papic.vault.core.backup

import com.papic.vault.core.crypto.EncryptedBlobStore
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.database.AttachmentEntity
import com.papic.vault.core.database.CredentialEntity
import com.papic.vault.core.database.CredentialFieldEntity
import com.papic.vault.core.database.FamilyProfileEntity
import com.papic.vault.core.database.NoteEntity
import com.papic.vault.core.database.VaultDao
import com.papic.vault.core.datastore.VaultHeaderState
import com.papic.vault.core.model.BackupHeaderJson
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

@Serializable
data class BackupProfileDto(
    val id: String,
    val name: String,
    val relationshipLabel: String,
    val isPrimary: Boolean,
    val requireReauth: Boolean,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupNoteDto(
    val id: String,
    val profileId: String,
    val title: String,
    val category: String,
    val tagsCsv: String,
    val body: String,
    val isConfidential: Boolean,
    val isFavorite: Boolean,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupFieldDto(
    val id: String,
    val fieldKey: String,
    val fieldLabel: String,
    val fieldType: String,
    val sensitivityTier: String,
    val value: String,
    val maskedHint: String,
    val sortOrder: Int
)

@Serializable
data class BackupCredentialDto(
    val id: String,
    val profileId: String,
    val categoryType: String,
    val customCategoryName: String,
    val title: String,
    val subtitlePreview: String,
    val tagsCsv: String,
    val isFavorite: Boolean,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val fields: List<BackupFieldDto>
)

@Serializable
data class BackupAttachmentDto(
    val id: String,
    val profileId: String,
    val ownerType: String,
    val ownerId: String,
    val displayName: String,
    val mimeType: String,
    val byteSize: Long,
    val sha256Plaintext: String,
    val createdAt: Long,
    val dataB64: String
)

@Serializable
data class BackupPayloadDto(
    val schemaVersion: Int = 1,
    val exportedAtUtc: Long,
    val profiles: List<BackupProfileDto>,
    val notes: List<BackupNoteDto>,
    val credentials: List<BackupCredentialDto>,
    val attachments: List<BackupAttachmentDto>,
    val payloadIntegritySha256: String = ""
)

data class DecryptedBackupPreview(
    val header: BackupHeaderJson,
    val payload: BackupPayloadDto,
    val recoveredDek: ByteArray
)

/**
 * Handles offline authenticated encrypted `.pvault` export and recovery-phrase restore.
 *
 * Binary Envelope Format:
 * [4B Magic "PVLT"] [2B Version 0x0001] [4B HeaderLen] [HeaderJson UTF-8] [AES-256-GCM Ciphertext (AAD = Magic..Header)]
 */
object VaultBackupEngine {

    private val MAGIC = byteArrayOf('P'.code.toByte(), 'V'.code.toByte(), 'L'.code.toByte(), 'T'.code.toByte())
    private const val FORMAT_VERSION: Short = 1
    private const val MAX_BACKUP_FILE_BYTES = 100 * 1024 * 1024 // 100 MB cap against OOM injection
    private const val MAX_DECOMPRESSED_BYTES = 120 * 1024 * 1024 // 120 MB cap against GZIP bomb
    private const val MAX_HEADER_BYTES = 256 * 1024 // 256 KB max header JSON
    private const val MIN_KDF_MEM_KIB = 16384
    private const val MAX_KDF_MEM_KIB = 131072 // 128 MiB max to prevent Argon2 DoS/OOM via forged header
    private const val MAX_KDF_ITERATIONS = 10
    private const val MAX_KDF_PARALLELISM = 4

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun readStreamBounded(input: InputStream, maxBytes: Int, errMsg: String): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read == -1) break
            total += read
            if (total > maxBytes) throw IllegalArgumentException(errMsg)
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    suspend fun exportEncryptedBackup(
        dao: VaultDao,
        blobStore: EncryptedBlobStore,
        headerState: VaultHeaderState,
        dek: ByteArray,
        includeAttachments: Boolean,
        outputStream: OutputStream
    ): Int {
        val profiles = dao.getAllProfiles().map {
            BackupProfileDto(
                id = it.id, name = it.name, relationshipLabel = it.relationshipLabel,
                isPrimary = it.isPrimary, requireReauth = it.requireReauth,
                sortOrder = it.sortOrder, createdAt = it.createdAt, updatedAt = it.updatedAt
            )
        }

        val notes = dao.getAllNotes().map { n ->
            val body = if (n.isConfidential && n.encBody != null) {
                VaultCryptoEngine.decryptStringField(n.encBody, dek, "NOTE|${n.profileId}|${n.id}")
            } else {
                n.bodyPlain.orEmpty()
            }
            BackupNoteDto(
                id = n.id, profileId = n.profileId, title = n.title, category = n.category,
                tagsCsv = n.tagsCsv, body = body, isConfidential = n.isConfidential,
                isFavorite = n.isFavorite, isPinned = n.isPinned,
                createdAt = n.createdAt, updatedAt = n.updatedAt
            )
        }

        val allFields = dao.getAllCredentialFields().groupBy { it.credentialId }
        val credentials = dao.getAllCredentials().map { c ->
            val fields = (allFields[c.id] ?: emptyList()).sortedBy { it.sortOrder }.map { f ->
                val value = if (f.encValue != null) {
                    VaultCryptoEngine.decryptStringField(f.encValue, dek, "FIELD|${c.profileId}|${c.id}|${f.fieldKey}")
                } else {
                    f.plainValue.orEmpty()
                }
                BackupFieldDto(
                    id = f.id, fieldKey = f.fieldKey, fieldLabel = f.fieldLabel,
                    fieldType = f.fieldType, sensitivityTier = f.sensitivityTier,
                    value = value, maskedHint = f.maskedHint, sortOrder = f.sortOrder
                )
            }
            BackupCredentialDto(
                id = c.id, profileId = c.profileId, categoryType = c.categoryType,
                customCategoryName = c.customCategoryName, title = c.title,
                subtitlePreview = c.subtitlePreview, tagsCsv = c.tagsCsv,
                isFavorite = c.isFavorite, isPinned = c.isPinned,
                createdAt = c.createdAt, updatedAt = c.updatedAt, fields = fields
            )
        }

        val attachments = if (includeAttachments) {
            dao.getAllAttachments().mapNotNull { a ->
                val bytes = blobStore.readDecryptedBlob(a.id, dek) ?: return@mapNotNull null
                BackupAttachmentDto(
                    id = a.id, profileId = a.profileId, ownerType = a.ownerType, ownerId = a.ownerId,
                    displayName = a.displayName, mimeType = a.mimeType, byteSize = a.byteSize,
                    sha256Plaintext = a.sha256Plaintext, createdAt = a.createdAt,
                    dataB64 = VaultCryptoEngine.toBase64(bytes)
                )
            }
        } else emptyList()

        val now = System.currentTimeMillis()
        val unsignedPayload = BackupPayloadDto(
            schemaVersion = 1,
            exportedAtUtc = now,
            profiles = profiles,
            notes = notes,
            credentials = credentials,
            attachments = attachments
        )
        val contentHash = VaultCryptoEngine.sha256Hex(json.encodeToString(unsignedPayload).toByteArray(Charsets.UTF_8))
        val signedPayload = unsignedPayload.copy(payloadIntegritySha256 = contentHash)

        // Compress JSON payload with GZIP
        val compressedBytes = ByteArrayOutputStream().use { baos ->
            GZIPOutputStream(baos).use { gz ->
                gz.write(json.encodeToString(signedPayload).toByteArray(Charsets.UTF_8))
            }
            baos.toByteArray()
        }

        // Build authenticated cleartext header containing Recovery Slot metadata
        val backupNonce = VaultCryptoEngine.generateSalt()
        val headerObj = BackupHeaderJson(
            schemaVersion = 1,
            appVersionCode = 100,
            createdAtUtc = now,
            vaultUuid = headerState.vaultUuid,
            kdfMemoryKiB = VaultCryptoEngine.ARGON2_MEMORY_KIB,
            kdfIterations = VaultCryptoEngine.ARGON2_ITERATIONS,
            kdfParallelism = VaultCryptoEngine.ARGON2_PARALLELISM,
            recoverySaltB64 = headerState.recoverySaltB64,
            wrappedDekRecoveryB64 = headerState.recoveryWrappedDekB64,
            backupHkdfNonceB64 = VaultCryptoEngine.toBase64(backupNonce)
        )
        val headerBytes = json.encodeToString(headerObj).toByteArray(Charsets.UTF_8)

        // Prefix bytes (Magic + Version + HeaderLen + HeaderJson) bound as AEAD AAD
        val aadBytes = ByteArrayOutputStream().use { baos ->
            DataOutputStream(baos).use { dos ->
                dos.write(MAGIC)
                dos.writeShort(FORMAT_VERSION.toInt())
                dos.writeInt(headerBytes.size)
                dos.write(headerBytes)
            }
            baos.toByteArray()
        }

        val backupKey = VaultCryptoEngine.deriveSubkey(
            dek = dek,
            info = "PAPIC-BACKUP-ARCHIVE-V1",
            salt = backupNonce
        )
        val ciphertext = try {
            VaultCryptoEngine.encryptAesGcm(compressedBytes, backupKey, aad = aadBytes)
        } finally {
            backupKey.fill(0)
        }

        outputStream.use { os ->
            os.write(aadBytes)
            os.write(ciphertext)
            os.flush()
        }

        return notes.size + credentials.size
    }

    fun decryptAndVerifyBackup(
        inputStream: InputStream,
        normalizedPhrase: String
    ): DecryptedBackupPreview {
        val raw = inputStream.use {
            readStreamBounded(it, MAX_BACKUP_FILE_BYTES, "Ukuran berkas cadangan melebihi batas aman (100 MB).")
        }
        if (raw.size < 16) throw IllegalArgumentException("Berkas cadangan rusak atau tidak lengkap.")

        val dis = DataInputStream(raw.inputStream())
        val magic = ByteArray(4)
        dis.readFully(magic)
        if (!magic.contentEquals(MAGIC)) {
            throw IllegalArgumentException("Berkas yang dipilih bukan format cadangan PAPIC Vault (.pvault).")
        }

        val version = dis.readShort()
        if (version < 1 || version > FORMAT_VERSION) {
            throw IllegalArgumentException("Versi cadangan ($version) tidak didukung. Perbarui PAPIC Vault.")
        }

        val headerLen = dis.readInt()
        if (headerLen <= 0 || headerLen > MAX_HEADER_BYTES || 10 + headerLen >= raw.size) {
            throw IllegalArgumentException("Header berkas cadangan tidak valid atau terpotong.")
        }

        val headerBytes = ByteArray(headerLen)
        dis.readFully(headerBytes)
        val header = json.decodeFromString<BackupHeaderJson>(String(headerBytes, Charsets.UTF_8))

        // Enforce strict KDF parameter bounds BEFORE running Argon2id to block DoS/OOM header injection
        if (header.kdfMemoryKiB !in MIN_KDF_MEM_KIB..MAX_KDF_MEM_KIB ||
            header.kdfIterations !in 1..MAX_KDF_ITERATIONS ||
            header.kdfParallelism !in 1..MAX_KDF_PARALLELISM
        ) {
            throw SecurityException("Parameter keamanan header cadangan tidak valid atau telah dimodifikasi.")
        }

        val aadBytes = raw.copyOfRange(0, 10 + headerLen)
        val ciphertext = raw.copyOfRange(10 + headerLen, raw.size)

        // 1. Unwrap DEK using 12-word recovery phrase
        val recoveredDek = try {
            VaultCryptoEngine.unwrapDekWithRecoveryPhrase(
                wrappedBlob = VaultCryptoEngine.fromBase64(header.wrappedDekRecoveryB64),
                normalizedPhrase = normalizedPhrase,
                recoverySalt = VaultCryptoEngine.fromBase64(header.recoverySaltB64),
                vaultUuid = header.vaultUuid,
                memoryKiB = header.kdfMemoryKiB,
                iterations = header.kdfIterations,
                parallelism = header.kdfParallelism
            )
        } catch (_: Exception) {
            throw SecurityException("Recovery phrase 12 kata tidak cocok dengan berkas cadangan ini.")
        }

        // 2. Derive backup file key & decrypt authenticated payload (AAD authenticates entire header)
        val backupNonce = VaultCryptoEngine.fromBase64(header.backupHkdfNonceB64)
        val backupKey = VaultCryptoEngine.deriveSubkey(recoveredDek, "PAPIC-BACKUP-ARCHIVE-V1", backupNonce)
        val compressedBytes = try {
            VaultCryptoEngine.decryptAesGcm(ciphertext, backupKey, aad = aadBytes)
        } catch (_: Exception) {
            recoveredDek.fill(0)
            throw IllegalStateException("Integritas berkas cadangan gagal diverifikasi (berkas rusak atau dimodifikasi).")
        } finally {
            backupKey.fill(0)
        }

        // Bounded GZIP decompression to block GZIP zip-bomb attacks
        val payloadJson = GZIPInputStream(compressedBytes.inputStream()).use { gz ->
            String(
                readStreamBounded(gz, MAX_DECOMPRESSED_BYTES, "Isi cadangan melebihi batas dekompresi aman."),
                Charsets.UTF_8
            )
        }
        val payload = json.decodeFromString<BackupPayloadDto>(payloadJson)

        // 3. Verify SHA-256 content manifest
        val verifyCopy = payload.copy(payloadIntegritySha256 = "")
        val expectedHash = VaultCryptoEngine.sha256Hex(json.encodeToString(verifyCopy).toByteArray(Charsets.UTF_8))
        if (payload.payloadIntegritySha256.isNotEmpty() && payload.payloadIntegritySha256 != expectedHash) {
            recoveredDek.fill(0)
            throw IllegalStateException("Checksum isi cadangan tidak cocok. Pemulihan dibatalkan.")
        }

        return DecryptedBackupPreview(header = header, payload = payload, recoveredDek = recoveredDek)
    }

    suspend fun importPayloadIntoDatabase(
        payload: BackupPayloadDto,
        dao: VaultDao,
        blobStore: EncryptedBlobStore,
        targetDek: ByteArray,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) {
            dao.clearAllProfilesCascade()
            blobStore.deleteAllBlobs()
        }

        val existingProfilesByName = dao.getAllProfiles().associateBy { it.name.lowercase() }
        val profileIdMap = mutableMapOf<String, String>()

        for (p in payload.profiles) {
            val existing = existingProfilesByName[p.name.lowercase()]
            val finalProfileId = if (!replaceExisting && existing != null) {
                existing.id
            } else {
                dao.upsertProfile(
                    FamilyProfileEntity(
                        id = p.id, name = p.name, relationshipLabel = p.relationshipLabel,
                        isPrimary = if (replaceExisting) p.isPrimary else (existingProfilesByName.isEmpty() && p.isPrimary),
                        requireReauth = p.requireReauth, sortOrder = p.sortOrder,
                        createdAt = p.createdAt, updatedAt = p.updatedAt
                    )
                )
                p.id
            }
            profileIdMap[p.id] = finalProfileId
        }

        for (n in payload.notes) {
            val mappedProfileId = profileIdMap[n.profileId] ?: continue
            val encBody = if (n.isConfidential) {
                VaultCryptoEngine.encryptStringField(n.body, targetDek, "NOTE|$mappedProfileId|${n.id}")
            } else null
            dao.upsertNote(
                NoteEntity(
                    id = n.id, profileId = mappedProfileId, title = n.title,
                    category = n.category, tagsCsv = n.tagsCsv,
                    bodyPlain = if (n.isConfidential) null else n.body,
                    encBody = encBody, isConfidential = n.isConfidential,
                    isFavorite = n.isFavorite, isPinned = n.isPinned,
                    createdAt = n.createdAt, updatedAt = n.updatedAt
                )
            )
        }

        for (c in payload.credentials) {
            val mappedProfileId = profileIdMap[c.profileId] ?: continue
            val entity = CredentialEntity(
                id = c.id, profileId = mappedProfileId, categoryType = c.categoryType,
                customCategoryName = c.customCategoryName, title = c.title,
                subtitlePreview = c.subtitlePreview, tagsCsv = c.tagsCsv,
                isFavorite = c.isFavorite, isPinned = c.isPinned,
                createdAt = c.createdAt, updatedAt = c.updatedAt
            )
            val fields = c.fields.map { f ->
                val needsEnc = f.sensitivityTier != "STANDARD"
                val encVal = if (needsEnc && f.value.isNotEmpty()) {
                    VaultCryptoEngine.encryptStringField(f.value, targetDek, "FIELD|$mappedProfileId|${c.id}|${f.fieldKey}")
                } else null
                CredentialFieldEntity(
                    id = f.id, credentialId = c.id, fieldKey = f.fieldKey,
                    fieldLabel = f.fieldLabel, fieldType = f.fieldType,
                    sensitivityTier = f.sensitivityTier,
                    plainValue = if (needsEnc) null else f.value,
                    encValue = encVal, maskedHint = f.maskedHint, sortOrder = f.sortOrder
                )
            }
            dao.saveCredentialWithFields(entity, fields)
        }

        for (a in payload.attachments) {
            val mappedProfileId = profileIdMap[a.profileId] ?: continue
            val bytes = VaultCryptoEngine.fromBase64(a.dataB64)
            if (bytes.size > 15 * 1024 * 1024) continue
            val sha = blobStore.writeEncryptedBlob(a.id, bytes, targetDek)
            if (a.sha256Plaintext.isNotEmpty() && sha != a.sha256Plaintext) {
                blobStore.deleteBlob(a.id)
                throw IllegalStateException("Integritas lampiran '${a.displayName}' tidak valid.")
            }
            dao.upsertAttachment(
                AttachmentEntity(
                    id = a.id, profileId = mappedProfileId, ownerType = a.ownerType,
                    ownerId = a.ownerId, displayName = a.displayName, mimeType = a.mimeType,
                    byteSize = bytes.size.toLong(), sha256Plaintext = sha, createdAt = a.createdAt
                )
            )
        }
    }
}
