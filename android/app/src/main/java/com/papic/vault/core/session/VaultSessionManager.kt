package com.papic.vault.core.session

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import com.papic.vault.core.backup.DecryptedBackupPreview
import com.papic.vault.core.backup.VaultBackupEngine
import com.papic.vault.core.crypto.Bip39MnemonicEngine
import com.papic.vault.core.crypto.EncryptedBlobStore
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.database.ActivityLogEntity
import com.papic.vault.core.database.FamilyProfileEntity
import com.papic.vault.core.database.PapicVaultDatabase
import com.papic.vault.core.database.VaultDao
import com.papic.vault.core.datastore.VaultHeaderState
import com.papic.vault.core.datastore.VaultHeaderStore
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import javax.crypto.Cipher

sealed interface VaultLockState {
    data object Loading : VaultLockState
    data object OnboardingRequired : VaultLockState
    data object Locked : VaultLockState
    data class Unlocked(val activeProfileId: String) : VaultLockState
}

data class ClipboardCountdownState(
    val label: String = "",
    val remainingSeconds: Int = 0
)

class VaultSessionManager(
    private val context: Context,
    val headerStore: VaultHeaderStore,
    val bip39: Bip39MnemonicEngine,
    val blobStore: EncryptedBlobStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _lockState = MutableStateFlow<VaultLockState>(VaultLockState.Loading)
    val lockState: StateFlow<VaultLockState> = _lockState.asStateFlow()

    private val _headerState = MutableStateFlow(VaultHeaderState())
    val headerState: StateFlow<VaultHeaderState> = _headerState.asStateFlow()

    private val _clipboardState = MutableStateFlow(ClipboardCountdownState())
    val clipboardState: StateFlow<ClipboardCountdownState> = _clipboardState.asStateFlow()

    private val _isPrivacyVeilVisible = MutableStateFlow(false)
    val isPrivacyVeilVisible: StateFlow<Boolean> = _isPrivacyVeilVisible.asStateFlow()

    // Sensitive volatile state — strictly zeroized on lock
    @Volatile
    private var activeDek: ByteArray? = null

    @Volatile
    private var activeDb: PapicVaultDatabase? = null

    @Volatile
    var suppressNextBackgroundLock: Boolean = false

    private var inactivityJob: Job? = null
    private var clipboardJob: Job? = null

    init {
        scope.launch {
            headerStore.stateFlow.collect { state ->
                _headerState.value = state
                if (_lockState.value is VaultLockState.Loading) {
                    _lockState.value = if (state.isInitialized) {
                        VaultLockState.Locked
                    } else {
                        VaultLockState.OnboardingRequired
                    }
                }
            }
        }
    }

    fun setPrivacyVeil(visible: Boolean) {
        _isPrivacyVeilVisible.value = visible
    }

    fun requireDek(): ByteArray = activeDek ?: throw IllegalStateException("Brankas terkunci")

    fun requireDao(): VaultDao = activeDb?.vaultDao() ?: throw IllegalStateException("Database brankas terkunci")

    fun onUserInteraction() {
        if (_lockState.value is VaultLockState.Unlocked) {
            restartInactivityTimer()
        }
    }

    private fun restartInactivityTimer() {
        inactivityJob?.cancel()
        val timeoutSec = _headerState.value.autoLockSeconds.coerceAtLeast(30)
        inactivityJob = scope.launch {
            delay(timeoutSec * 1000L)
            lockVault()
        }
    }

    fun onAppBackgrounded() {
        if (suppressNextBackgroundLock) {
            suppressNextBackgroundLock = false
            return
        }
        if (_lockState.value is VaultLockState.Unlocked) {
            val graceSec = _headerState.value.backgroundGraceSeconds
            if (graceSec <= 0) {
                lockVault()
            } else {
                inactivityJob?.cancel()
                inactivityJob = scope.launch {
                    delay(graceSec * 1000L)
                    lockVault()
                }
            }
        }
    }

    fun lockVault() {
        inactivityJob?.cancel()
        activeDb?.close()
        activeDb = null
        activeDek?.fill(0)
        activeDek = null
        if (_headerState.value.isInitialized) {
            _lockState.value = VaultLockState.Locked
        }
    }

    suspend fun initializeNewVault(
        primaryProfileName: String,
        pin: String,
        recoveryWords: List<String>
    ): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val vaultUuid = UUID.randomUUID().toString()
            val dek = VaultCryptoEngine.generateDek()
            val pinSalt = VaultCryptoEngine.generateSalt()
            val recoverySalt = VaultCryptoEngine.generateSalt()

            val normalizedPhrase = bip39.normalizePhrase(recoveryWords)
            val wrappedPin = VaultCryptoEngine.wrapDekWithPinHardwareBound(dek, pin, pinSalt, vaultUuid)
            val wrappedRecovery = VaultCryptoEngine.wrapDekWithRecoveryPhrase(dek, normalizedPhrase, recoverySalt, vaultUuid)

            PapicVaultDatabase.deleteDatabaseFiles(context)
            blobStore.deleteAllBlobs()

            val db = PapicVaultDatabase.openEncrypted(context, dek)
            val now = System.currentTimeMillis()
            val profileId = UUID.randomUUID().toString()
            db.vaultDao().upsertProfile(
                FamilyProfileEntity(
                    id = profileId,
                    name = primaryProfileName.trim().ifEmpty { "Saya" },
                    relationshipLabel = "Pribadi",
                    isPrimary = true,
                    requireReauth = false,
                    sortOrder = 0,
                    createdAt = now,
                    updatedAt = now
                )
            )

            headerStore.saveInitializedVault(
                vaultUuid = vaultUuid,
                pinSaltB64 = VaultCryptoEngine.toBase64(pinSalt),
                pinWrappedDekB64 = VaultCryptoEngine.toBase64(wrappedPin),
                recoverySaltB64 = VaultCryptoEngine.toBase64(recoverySalt),
                recoveryWrappedDekB64 = VaultCryptoEngine.toBase64(wrappedRecovery),
                activeProfileId = profileId,
                disclaimerVersion = 1
            )

            activeDek = dek
            activeDb = db
            _lockState.value = VaultLockState.Unlocked(profileId)
            restartInactivityTimer()
        }
    }

    suspend fun unlockWithPin(pin: String): Result<Unit> = withContext(Dispatchers.Default) {
        val state = headerStore.getSnapshot()
        val rem = state.remainingCooldownMs()
        if (rem > 0L) {
            return@withContext Result.failure(IllegalStateException("Brankas dalam masa tunggu. Coba lagi dalam ${(rem / 1000) + 1} detik."))
        }
        return@withContext try {
            val pinSalt = VaultCryptoEngine.fromBase64(state.pinSaltB64)
            val wrapped = VaultCryptoEngine.fromBase64(state.pinWrappedDekB64)
            val dek = VaultCryptoEngine.unwrapDekWithPinHardwareBound(wrapped, pin, pinSalt, state.vaultUuid)
            openSessionWithDek(dek, state.activeProfileId)
            headerStore.resetFailedAttempts()
            logActivity("LOGIN_PIN", "Login Brankas (PIN)", "Berhasil membuka kunci dengan PIN 6-digit")
            Result.success(Unit)
        } catch (_: Exception) {
            val (attempts, cooldownMs) = headerStore.recordFailedPinAttempt()
            val msg = if (cooldownMs > 0L) {
                "PIN salah ($attempts×). Tunggu ${cooldownMs / 1000} detik sebelum mencoba lagi."
            } else {
                "PIN salah. Sisa ${5 - attempts} percobaan sebelum jeda keamanan."
            }
            Result.failure(SecurityException(msg))
        }
    }

    suspend fun verifyPinForReauth(pin: String): Boolean = withContext(Dispatchers.Default) {
        val state = headerStore.getSnapshot()
        return@withContext try {
            val pinSalt = VaultCryptoEngine.fromBase64(state.pinSaltB64)
            val wrapped = VaultCryptoEngine.fromBase64(state.pinWrappedDekB64)
            val testDek = VaultCryptoEngine.unwrapDekWithPinHardwareBound(wrapped, pin, pinSalt, state.vaultUuid)
            testDek.fill(0)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun unlockWithBiometricCipher(cipher: Cipher): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val state = headerStore.getSnapshot()
            val wrapped = VaultCryptoEngine.fromBase64(state.bioWrappedDekB64)
            val dek = VaultCryptoEngine.unwrapDekWithAuthenticatedBioCipher(wrapped, cipher)
            openSessionWithDek(dek, state.activeProfileId)
            headerStore.resetFailedAttempts()
            logActivity("LOGIN_BIO", "Login Brankas (Biometrik)", "Berhasil membuka kunci dengan sensor biometrik")
        }
    }

    suspend fun enableBiometricsWithCipher(cipher: Cipher): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val dek = requireDek()
            val wrapped = VaultCryptoEngine.wrapDekWithAuthenticatedBioCipher(dek, cipher)
            headerStore.updateBiometricSlot(true, VaultCryptoEngine.toBase64(wrapped))
        }
    }

    suspend fun disableBiometrics() {
        headerStore.updateBiometricSlot(false, "")
    }

    suspend fun changePin(oldPin: String, newPin: String): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            if (!verifyPinForReauth(oldPin)) throw SecurityException("PIN saat ini salah.")
            val dek = requireDek()
            val state = headerStore.getSnapshot()
            val newSalt = VaultCryptoEngine.generateSalt()
            val wrapped = VaultCryptoEngine.wrapDekWithPinHardwareBound(dek, newPin, newSalt, state.vaultUuid)
            headerStore.updatePinSlot(
                pinSaltB64 = VaultCryptoEngine.toBase64(newSalt),
                pinWrappedDekB64 = VaultCryptoEngine.toBase64(wrapped)
            )
        }
    }

    suspend fun recoverWithPhraseAndSetNewPin(
        words: List<String>,
        newPin: String
    ): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val validation = bip39.validate(words)
            if (validation !is Bip39MnemonicEngine.ValidationResult.Valid) {
                throw IllegalArgumentException("12 kata Recovery Phrase tidak valid. Periksa ejaan dan urutan kata.")
            }
            val state = headerStore.getSnapshot()
            val normalized = bip39.normalizePhrase(validation.normalizedWords)
            val dek = try {
                VaultCryptoEngine.unwrapDekWithRecoveryPhrase(
                    wrappedBlob = VaultCryptoEngine.fromBase64(state.recoveryWrappedDekB64),
                    normalizedPhrase = normalized,
                    recoverySalt = VaultCryptoEngine.fromBase64(state.recoverySaltB64),
                    vaultUuid = state.vaultUuid
                )
            } catch (_: Exception) {
                throw SecurityException("Recovery Phrase tidak cocok dengan brankas ini.")
            }
            val newSalt = VaultCryptoEngine.generateSalt()
            val wrappedPin = VaultCryptoEngine.wrapDekWithPinHardwareBound(dek, newPin, newSalt, state.vaultUuid)
            headerStore.updatePinSlot(
                pinSaltB64 = VaultCryptoEngine.toBase64(newSalt),
                pinWrappedDekB64 = VaultCryptoEngine.toBase64(wrappedPin)
            )
            openSessionWithDek(dek, state.activeProfileId)
        }
    }

    suspend fun rotateRecoveryPhrase(newWords: List<String>): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val dek = requireDek()
            val state = headerStore.getSnapshot()
            val normalized = bip39.normalizePhrase(newWords)
            val newSalt = VaultCryptoEngine.generateSalt()
            val wrapped = VaultCryptoEngine.wrapDekWithRecoveryPhrase(dek, normalized, newSalt, state.vaultUuid)
            headerStore.updateRecoverySlot(
                recoverySaltB64 = VaultCryptoEngine.toBase64(newSalt),
                recoveryWrappedDekB64 = VaultCryptoEngine.toBase64(wrapped)
            )
        }
    }

    suspend fun exportBackup(includeAttachments: Boolean, outputStream: OutputStream): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val count = VaultBackupEngine.exportEncryptedBackup(
                    dao = requireDao(),
                    blobStore = blobStore,
                    headerState = headerStore.getSnapshot(),
                    dek = requireDek(),
                    includeAttachments = includeAttachments,
                    outputStream = outputStream
                )
                headerStore.updateLastBackupEpoch(System.currentTimeMillis())
                logActivity("BACKUP", "Ekspor Cadangan (.pvault)", "$count item dicadangkan terenkripsi")
                count
            }
        }

    /**
     * Writes an encrypted `.pvault` file into internal cache (`cacheDir/exports/`)
     * so it can be shared directly to Google Drive / Cloud via Android Share Sheet (FileProvider)
     * without PAPIC Vault ever needing INTERNET permission.
     */
    suspend fun exportBackupToShareFile(includeAttachments: Boolean): Result<Pair<File, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val exportDir = File(context.cacheDir, "exports").apply {
                    if (exists()) listFiles()?.forEach { it.delete() }
                    mkdirs()
                }
                val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
                val outFile = File(exportDir, "papic-vault-backup-$stamp.pvault")
                val count = FileOutputStream(outFile).use { fos ->
                    VaultBackupEngine.exportEncryptedBackup(
                        dao = requireDao(),
                        blobStore = blobStore,
                        headerState = headerStore.getSnapshot(),
                        dek = requireDek(),
                        includeAttachments = includeAttachments,
                        outputStream = fos
                    )
                }
                headerStore.updateLastBackupEpoch(System.currentTimeMillis())
                logActivity("BACKUP", "Bagikan Backup ke Cloud/Drive", "$count item dikemas terenkripsi (.pvault)")
                outFile to count
            }
        }

    fun logActivity(actionType: String, title: String, detail: String = "") {
        val dao = activeDb?.vaultDao() ?: return
        scope.launch(Dispatchers.IO) {
            runCatching {
                dao.insertActivityLog(
                    ActivityLogEntity(
                        id = UUID.randomUUID().toString(),
                        actionType = actionType,
                        title = title,
                        detail = detail,
                        timestampEpochMs = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun markDataModified(actionType: String, title: String, detail: String = "") {
        scope.launch(Dispatchers.IO) {
            runCatching {
                headerStore.updateLastDataModifiedEpoch(System.currentTimeMillis())
            }
        }
        logActivity(actionType, title, detail)
    }

    suspend fun decryptBackupPreview(inputStream: InputStream, words: List<String>): Result<DecryptedBackupPreview> =
        withContext(Dispatchers.Default) {
            runCatching {
                val validation = bip39.validate(words)
                if (validation !is Bip39MnemonicEngine.ValidationResult.Valid) {
                    throw IllegalArgumentException("12 kata Recovery Phrase tidak valid (periksa ejaan & urutan).")
                }
                VaultBackupEngine.decryptAndVerifyBackup(
                    inputStream = inputStream,
                    normalizedPhrase = bip39.normalizePhrase(validation.normalizedWords)
                )
            }
        }

    suspend fun restoreFreshFromBackup(
        preview: DecryptedBackupPreview,
        newPin: String
    ): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val dek = preview.recoveredDek
            val vaultUuid = preview.header.vaultUuid
            val pinSalt = VaultCryptoEngine.generateSalt()
            val wrappedPin = VaultCryptoEngine.wrapDekWithPinHardwareBound(dek, newPin, pinSalt, vaultUuid)

            PapicVaultDatabase.deleteDatabaseFiles(context)
            blobStore.deleteAllBlobs()

            val db = PapicVaultDatabase.openEncrypted(context, dek)
            VaultBackupEngine.importPayloadIntoDatabase(
                payload = preview.payload,
                dao = db.vaultDao(),
                blobStore = blobStore,
                targetDek = dek,
                replaceExisting = true
            )

            val profiles = db.vaultDao().getAllProfiles()
            val primaryId = profiles.firstOrNull { it.isPrimary }?.id
                ?: profiles.firstOrNull()?.id
                ?: UUID.randomUUID().also { newId ->
                    val now = System.currentTimeMillis()
                    db.vaultDao().upsertProfile(
                        FamilyProfileEntity(newId.toString(), "Saya", "Pribadi", true, false, 0, now, now)
                    )
                }.toString()

            headerStore.saveInitializedVault(
                vaultUuid = vaultUuid,
                pinSaltB64 = VaultCryptoEngine.toBase64(pinSalt),
                pinWrappedDekB64 = VaultCryptoEngine.toBase64(wrappedPin),
                recoverySaltB64 = preview.header.recoverySaltB64,
                recoveryWrappedDekB64 = preview.header.wrappedDekRecoveryB64,
                activeProfileId = primaryId,
                disclaimerVersion = 1
            )

            activeDek = dek
            activeDb = db
            _lockState.value = VaultLockState.Unlocked(primaryId)
            restartInactivityTimer()
        }
    }

    suspend fun restoreIntoActiveVault(
        preview: DecryptedBackupPreview,
        replaceExisting: Boolean
    ): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val dek = requireDek()
            val dao = requireDao()
            VaultBackupEngine.importPayloadIntoDatabase(
                payload = preview.payload,
                dao = dao,
                blobStore = blobStore,
                targetDek = dek,
                replaceExisting = replaceExisting
            )
            preview.recoveredDek.fill(0)
            val profiles = dao.getAllProfiles()
            val firstId = profiles.firstOrNull { it.isPrimary }?.id ?: profiles.firstOrNull()?.id.orEmpty()
            if (firstId.isNotEmpty()) {
                selectProfile(firstId)
            }
        }
    }

    suspend fun selectProfile(profileId: String) {
        headerStore.setActiveProfileId(profileId)
        if (_lockState.value is VaultLockState.Unlocked) {
            _lockState.value = VaultLockState.Unlocked(profileId)
        }
    }

    suspend fun resetVaultCompletely() = withContext(Dispatchers.IO) {
        lockVault()
        PapicVaultDatabase.deleteDatabaseFiles(context)
        blobStore.deleteAllBlobs()
        VaultCryptoEngine.deleteAllHardwareKeys()
        headerStore.clearAll()
        _lockState.value = VaultLockState.OnboardingRequired
    }

    fun copySensitiveToClipboard(label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        cm.setPrimaryClip(clip)
        logActivity("COPY", "Menyalin $label", "Disalin ke clipboard (auto-clear)")

        val clearSec = _headerState.value.clipboardClearSeconds.coerceAtLeast(10)
        clipboardJob?.cancel()
        clipboardJob = scope.launch {
            for (rem in clearSec downTo 1) {
                _clipboardState.value = ClipboardCountdownState(label = label, remainingSeconds = rem)
                delay(1000L)
            }
            clearClipboardNow()
        }
    }

    fun clearClipboardNow() {
        clipboardJob?.cancel()
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            cm.clearPrimaryClip()
        } else {
            cm.setPrimaryClip(ClipData.newPlainText("", ""))
        }
        _clipboardState.value = ClipboardCountdownState()
    }

    private suspend fun openSessionWithDek(dek: ByteArray, preferredProfileId: String) {
        val db = PapicVaultDatabase.openEncrypted(context, dek)
        val profiles = db.vaultDao().getAllProfiles()
        val resolvedProfileId = profiles.firstOrNull { it.id == preferredProfileId }?.id
            ?: profiles.firstOrNull { it.isPrimary }?.id
            ?: profiles.firstOrNull()?.id
            ?: UUID.randomUUID().toString().also { id ->
                val now = System.currentTimeMillis()
                db.vaultDao().upsertProfile(
                    FamilyProfileEntity(id, "Saya", "Pribadi", true, false, 0, now, now)
                )
            }
        headerStore.setActiveProfileId(resolvedProfileId)
        activeDek = dek
        activeDb = db
        _lockState.value = VaultLockState.Unlocked(resolvedProfileId)
        restartInactivityTimer()
    }
}
