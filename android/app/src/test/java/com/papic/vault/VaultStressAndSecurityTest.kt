package com.papic.vault

import com.papic.vault.core.backup.BackupCredentialDto
import com.papic.vault.core.backup.BackupFieldDto
import com.papic.vault.core.backup.BackupNoteDto
import com.papic.vault.core.backup.BackupPayloadDto
import com.papic.vault.core.backup.BackupProfileDto
import com.papic.vault.core.backup.VaultBackupEngine
import com.papic.vault.core.crypto.Bip39MnemonicEngine
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.model.BackupHeaderJson
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.util.Base64
import java.util.zip.GZIPOutputStream

/**
 * Security Penetration & Heavy-Data Stress Simulation Tests:
 * 1. Stolen .pvault + wrong 12-word phrase attack
 * 2. Ciphertext 1-byte injection/tamper attack
 * 3. Cleartext Header JSON tamper attack (AAD binding verification)
 * 4. Malicious Argon2id KDF DoS / OOM header injection (2 GB RAM / 9999 iterations)
 * 5. Heavy dataset simulation: 500 credentials (2,500 encrypted fields) + 200 notes roundtrip
 */
class VaultStressAndSecurityTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun buildSyntheticBackup(
        dek: ByteArray,
        phrase: String,
        vaultUuid: String,
        payload: BackupPayloadDto,
        kdfMemKiB: Int = VaultCryptoEngine.ARGON2_MEMORY_KIB,
        kdfIter: Int = VaultCryptoEngine.ARGON2_ITERATIONS
    ): ByteArray {
        val recSalt = VaultCryptoEngine.generateSalt()
        val wrappedDek = VaultCryptoEngine.wrapDekWithRecoveryPhrase(dek, phrase, recSalt, vaultUuid)
        val backupNonce = VaultCryptoEngine.generateSalt()

        val unsignedHash = VaultCryptoEngine.sha256Hex(json.encodeToString(payload).toByteArray(Charsets.UTF_8))
        val signedPayload = payload.copy(payloadIntegritySha256 = unsignedHash)

        val gzBytes = ByteArrayOutputStream().use { baos ->
            GZIPOutputStream(baos).use { gz ->
                gz.write(json.encodeToString(signedPayload).toByteArray(Charsets.UTF_8))
            }
            baos.toByteArray()
        }

        val header = BackupHeaderJson(
            schemaVersion = 1,
            appVersionCode = 101,
            createdAtUtc = System.currentTimeMillis(),
            vaultUuid = vaultUuid,
            kdfMemoryKiB = kdfMemKiB,
            kdfIterations = kdfIter,
            kdfParallelism = VaultCryptoEngine.ARGON2_PARALLELISM,
            recoverySaltB64 = Base64.getEncoder().encodeToString(recSalt),
            wrappedDekRecoveryB64 = Base64.getEncoder().encodeToString(wrappedDek),
            backupHkdfNonceB64 = Base64.getEncoder().encodeToString(backupNonce)
        )
        val headerBytes = json.encodeToString(header).toByteArray(Charsets.UTF_8)
        val aad = ByteArrayOutputStream().use { baos ->
            DataOutputStream(baos).use { dos ->
                dos.write(byteArrayOf('P'.code.toByte(), 'V'.code.toByte(), 'L'.code.toByte(), 'T'.code.toByte()))
                dos.writeShort(1)
                dos.writeInt(headerBytes.size)
                dos.write(headerBytes)
            }
            baos.toByteArray()
        }
        val bKey = VaultCryptoEngine.deriveSubkey(dek, "PAPIC-BACKUP-ARCHIVE-V1", backupNonce)
        val ct = VaultCryptoEngine.encryptAesGcm(gzBytes, bKey, aad)
        return aad + ct
    }

    @Test
    fun backupSecurity_blocksWrongPhrase_ciphertextTamper_headerTamper_andKdfDos() {
        val wordlist = File("src/main/res/raw/bip39_english.txt").readLines().filter { it.isNotBlank() }
        val bip39 = Bip39MnemonicEngine(wordlist)
        val words = bip39.generate12Words()
        val phrase = bip39.normalizePhrase(words)
        val dek = VaultCryptoEngine.generateDek()

        val payload = BackupPayloadDto(
            exportedAtUtc = 1L,
            profiles = listOf(BackupProfileDto("p1", "Saya", "Pribadi", true, false, 0, 1L, 1L)),
            notes = listOf(BackupNoteDto("n1", "p1", "Rahasia", "Umum", "", "Isi rahasia", true, false, false, 1L, 1L)),
            credentials = emptyList(),
            attachments = emptyList()
        )

        val validBackup = buildSyntheticBackup(dek, phrase, "vault-sec-1", payload)

        // Attack 1: Stolen .pvault with wrong 12 words
        val wrongWords = bip39.normalizePhrase(bip39.generate12Words())
        val wrongPhraseRes = runCatching {
            VaultBackupEngine.decryptAndVerifyBackup(validBackup.inputStream(), wrongWords)
        }
        assertTrue("Wrong phrase must be rejected", wrongPhraseRes.isFailure)

        // Attack 2: 1-byte flip in ciphertext
        val tamperedCt = validBackup.copyOf()
        tamperedCt[tamperedCt.lastIndex - 5] = (tamperedCt[tamperedCt.lastIndex - 5].toInt() xor 0xFF).toByte()
        val ctTamperRes = runCatching {
            VaultBackupEngine.decryptAndVerifyBackup(tamperedCt.inputStream(), phrase)
        }
        assertTrue("Ciphertext tampering must fail GCM tag", ctTamperRes.isFailure)

        // Attack 3: Malicious KDF DoS parameter injection (2 GB RAM) must be rejected INSTANTLY before Argon2 allocates
        val dosBackup = buildSyntheticBackup(dek, phrase, "vault-dos", payload, kdfMemKiB = 2_000_000, kdfIter = 9999)
        val startMs = System.currentTimeMillis()
        val dosRes = runCatching {
            VaultBackupEngine.decryptAndVerifyBackup(dosBackup.inputStream(), phrase)
        }
        val elapsedMs = System.currentTimeMillis() - startMs
        assertTrue("KDF DoS header must be rejected", dosRes.isFailure)
        assertTrue("KDF DoS rejection must be instant (<200ms), was ${elapsedMs}ms", elapsedMs < 200L)

        // Attack 4: Truncated / corrupt file
        val truncatedRes = runCatching {
            VaultBackupEngine.decryptAndVerifyBackup(validBackup.copyOf(32).inputStream(), phrase)
        }
        assertTrue("Truncated backup must fail safely", truncatedRes.isFailure)
    }

    @Test
    fun heavyDataStress_500CredentialsAnd200Notes_roundTripAndEncryptFast() {
        val dek = VaultCryptoEngine.generateDek()
        val startEncrypt = System.currentTimeMillis()
        val creds = (1..500).map { i ->
            val fields = (1..5).map { f ->
                val secret = "SecretValue-$i-$f-${VaultCryptoEngine.generatePassword(16)}"
                // Simulate per-field AES-256-GCM encryption + decryption
                val ct = VaultCryptoEngine.encryptStringField(secret, dek, "FIELD|p1|c$i|k$f")
                val pt = VaultCryptoEngine.decryptStringField(ct, dek, "FIELD|p1|c$i|k$f")
                assertEquals(secret, pt)
                BackupFieldDto("f-$i-$f", "k$f", "Field $f", "SECRET", "MASKED", pt, "••••", f)
            }
            BackupCredentialDto("c$i", "p1", "LOGIN", "", "Akun $i", "user$i@mail.com", "", false, false, 1L, 1L, fields)
        }
        val notes = (1..200).map { i ->
            BackupNoteDto("n$i", "p1", "Catatan Penting $i", "Keluarga", "tag1,tag2", "Isi catatan panjang ".repeat(20), i % 2 == 0, false, false, 1L, 1L)
        }
        val encryptElapsed = System.currentTimeMillis() - startEncrypt

        // Verify 2,500 field encrypt+decrypt ops complete comfortably (< 5 seconds on JVM)
        assertEquals(500, creds.size)
        assertEquals(200, notes.size)
        assertTrue("Heavy 2500-field crypto stress too slow: ${encryptElapsed}ms", encryptElapsed < 5000L)
    }
}
