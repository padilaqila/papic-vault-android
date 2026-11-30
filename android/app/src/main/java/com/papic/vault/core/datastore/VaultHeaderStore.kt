package com.papic.vault.core.datastore

import android.content.Context
import android.os.SystemClock
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.vaultHeaderDataStore: DataStore<Preferences> by preferencesDataStore(name = "papic_vault_header")

data class VaultHeaderState(
    val isInitialized: Boolean = false,
    val vaultUuid: String = "",
    val disclaimerVersion: Int = 0,
    val pinSaltB64: String = "",
    val pinWrappedDekB64: String = "",
    val bioEnabled: Boolean = false,
    val bioWrappedDekB64: String = "",
    val recoverySaltB64: String = "",
    val recoveryWrappedDekB64: String = "",
    val failedPinAttempts: Int = 0,
    val cooldownUntilElapsedMs: Long = 0L,
    val cooldownUntilEpochMs: Long = 0L,
    val autoLockSeconds: Int = 180,
    val backgroundGraceSeconds: Int = 0,
    val clipboardClearSeconds: Int = 30,
    val lastBackupEpochMs: Long = 0L,
    val lastDataModifiedEpochMs: Long = 0L,
    val activeProfileId: String = "",
    val bioPromptDismissed: Boolean = false,
    val isLightTheme: Boolean = false,
    val languageCode: String = if (Locale.getDefault().language.equals("en", ignoreCase = true)) "en" else "id"
) {
    /**
     * Returns true if new data was added/modified after last backup AND either
     * never backed up or >= 24 hours have passed since the last backup.
     */
    fun needsDailyBackupReminder(nowEpochMs: Long = System.currentTimeMillis()): Boolean {
        if (lastDataModifiedEpochMs <= 0L) return false
        val hasUnsavedChanges = lastDataModifiedEpochMs > lastBackupEpochMs
        if (!hasUnsavedChanges) return false
        val oneDayMs = 24L * 60L * 60L * 1000L
        return lastBackupEpochMs == 0L || (nowEpochMs - lastBackupEpochMs) >= oneDayMs
    }
    fun remainingCooldownMs(
        nowElapsedMs: Long = SystemClock.elapsedRealtime(),
        nowEpochMs: Long = System.currentTimeMillis()
    ): Long {
        val remElapsed = if (cooldownUntilElapsedMs > 0L) cooldownUntilElapsedMs - nowElapsedMs else 0L
        val remEpoch = if (cooldownUntilEpochMs > 0L) cooldownUntilEpochMs - nowEpochMs else 0L
        return maxOf(0L, remElapsed, remEpoch)
    }
}

class VaultHeaderStore(private val context: Context) {

    private object Keys {
        val IS_INITIALIZED = booleanPreferencesKey("is_initialized")
        val VAULT_UUID = stringPreferencesKey("vault_uuid")
        val DISCLAIMER_VERSION = intPreferencesKey("disclaimer_version")
        val PIN_SALT_B64 = stringPreferencesKey("pin_salt_b64")
        val PIN_WRAPPED_DEK_B64 = stringPreferencesKey("pin_wrapped_dek_b64")
        val BIO_ENABLED = booleanPreferencesKey("bio_enabled")
        val BIO_WRAPPED_DEK_B64 = stringPreferencesKey("bio_wrapped_dek_b64")
        val RECOVERY_SALT_B64 = stringPreferencesKey("recovery_salt_b64")
        val RECOVERY_WRAPPED_DEK_B64 = stringPreferencesKey("recovery_wrapped_dek_b64")
        val FAILED_PIN_ATTEMPTS = intPreferencesKey("failed_pin_attempts")
        val COOLDOWN_ELAPSED_MS = longPreferencesKey("cooldown_elapsed_ms")
        val COOLDOWN_EPOCH_MS = longPreferencesKey("cooldown_epoch_ms")
        val AUTO_LOCK_SECONDS = intPreferencesKey("auto_lock_seconds")
        val BG_GRACE_SECONDS = intPreferencesKey("bg_grace_seconds")
        val CLIPBOARD_CLEAR_SECONDS = intPreferencesKey("clipboard_clear_seconds")
        val LAST_BACKUP_EPOCH_MS = longPreferencesKey("last_backup_epoch_ms")
        val LAST_DATA_MODIFIED_EPOCH_MS = longPreferencesKey("last_data_modified_epoch_ms")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val BIO_PROMPT_DISMISSED = booleanPreferencesKey("bio_prompt_dismissed")
        val IS_LIGHT_THEME = booleanPreferencesKey("is_light_theme")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
    }

    val stateFlow: Flow<VaultHeaderState> = context.vaultHeaderDataStore.data.map { p ->
        VaultHeaderState(
            isInitialized = p[Keys.IS_INITIALIZED] ?: false,
            vaultUuid = p[Keys.VAULT_UUID] ?: "",
            disclaimerVersion = p[Keys.DISCLAIMER_VERSION] ?: 0,
            pinSaltB64 = p[Keys.PIN_SALT_B64] ?: "",
            pinWrappedDekB64 = p[Keys.PIN_WRAPPED_DEK_B64] ?: "",
            bioEnabled = p[Keys.BIO_ENABLED] ?: false,
            bioWrappedDekB64 = p[Keys.BIO_WRAPPED_DEK_B64] ?: "",
            recoverySaltB64 = p[Keys.RECOVERY_SALT_B64] ?: "",
            recoveryWrappedDekB64 = p[Keys.RECOVERY_WRAPPED_DEK_B64] ?: "",
            failedPinAttempts = p[Keys.FAILED_PIN_ATTEMPTS] ?: 0,
            cooldownUntilElapsedMs = p[Keys.COOLDOWN_ELAPSED_MS] ?: 0L,
            cooldownUntilEpochMs = p[Keys.COOLDOWN_EPOCH_MS] ?: 0L,
            autoLockSeconds = p[Keys.AUTO_LOCK_SECONDS] ?: 180,
            backgroundGraceSeconds = p[Keys.BG_GRACE_SECONDS] ?: 0,
            clipboardClearSeconds = p[Keys.CLIPBOARD_CLEAR_SECONDS] ?: 30,
            lastBackupEpochMs = p[Keys.LAST_BACKUP_EPOCH_MS] ?: 0L,
            lastDataModifiedEpochMs = p[Keys.LAST_DATA_MODIFIED_EPOCH_MS] ?: 0L,
            activeProfileId = p[Keys.ACTIVE_PROFILE_ID] ?: "",
            bioPromptDismissed = p[Keys.BIO_PROMPT_DISMISSED] ?: false,
            isLightTheme = p[Keys.IS_LIGHT_THEME] ?: false,
            languageCode = p[Keys.LANGUAGE_CODE] ?: if (Locale.getDefault().language.equals("en", ignoreCase = true)) "en" else "id"
        )
    }

    suspend fun getSnapshot(): VaultHeaderState = stateFlow.first()

    suspend fun saveInitializedVault(
        vaultUuid: String,
        pinSaltB64: String,
        pinWrappedDekB64: String,
        recoverySaltB64: String,
        recoveryWrappedDekB64: String,
        activeProfileId: String,
        disclaimerVersion: Int = 1
    ) {
        context.vaultHeaderDataStore.edit { p ->
            p[Keys.IS_INITIALIZED] = true
            p[Keys.VAULT_UUID] = vaultUuid
            p[Keys.DISCLAIMER_VERSION] = disclaimerVersion
            p[Keys.PIN_SALT_B64] = pinSaltB64
            p[Keys.PIN_WRAPPED_DEK_B64] = pinWrappedDekB64
            p[Keys.RECOVERY_SALT_B64] = recoverySaltB64
            p[Keys.RECOVERY_WRAPPED_DEK_B64] = recoveryWrappedDekB64
            p[Keys.ACTIVE_PROFILE_ID] = activeProfileId
            p[Keys.FAILED_PIN_ATTEMPTS] = 0
            p[Keys.COOLDOWN_ELAPSED_MS] = 0L
            p[Keys.COOLDOWN_EPOCH_MS] = 0L
        }
    }

    suspend fun updatePinSlot(pinSaltB64: String, pinWrappedDekB64: String) {
        context.vaultHeaderDataStore.edit { p ->
            p[Keys.PIN_SALT_B64] = pinSaltB64
            p[Keys.PIN_WRAPPED_DEK_B64] = pinWrappedDekB64
            p[Keys.FAILED_PIN_ATTEMPTS] = 0
            p[Keys.COOLDOWN_ELAPSED_MS] = 0L
            p[Keys.COOLDOWN_EPOCH_MS] = 0L
        }
    }

    suspend fun updateBiometricSlot(enabled: Boolean, bioWrappedDekB64: String) {
        context.vaultHeaderDataStore.edit { p ->
            p[Keys.BIO_ENABLED] = enabled
            p[Keys.BIO_WRAPPED_DEK_B64] = bioWrappedDekB64
        }
    }

    suspend fun updateRecoverySlot(recoverySaltB64: String, recoveryWrappedDekB64: String) {
        context.vaultHeaderDataStore.edit { p ->
            p[Keys.RECOVERY_SALT_B64] = recoverySaltB64
            p[Keys.RECOVERY_WRAPPED_DEK_B64] = recoveryWrappedDekB64
        }
    }

    /**
     * Records a failed PIN attempt and applies exponential cooldown using monotonic elapsedRealtime
     * paired with wall-clock epoch to resist system-clock tampering.
     */
    suspend fun recordFailedPinAttempt(): Pair<Int, Long> {
        var newAttempts = 0
        var cooldownMs = 0L
        context.vaultHeaderDataStore.edit { p ->
            newAttempts = (p[Keys.FAILED_PIN_ATTEMPTS] ?: 0) + 1
            p[Keys.FAILED_PIN_ATTEMPTS] = newAttempts
            cooldownMs = when {
                newAttempts < 5 -> 0L
                newAttempts == 5 -> 30_000L
                newAttempts in 6..7 -> 120_000L
                newAttempts in 8..9 -> 600_000L
                else -> 1_800_000L
            }
            if (cooldownMs > 0L) {
                p[Keys.COOLDOWN_ELAPSED_MS] = SystemClock.elapsedRealtime() + cooldownMs
                p[Keys.COOLDOWN_EPOCH_MS] = System.currentTimeMillis() + cooldownMs
            }
        }
        return newAttempts to cooldownMs
    }

    suspend fun resetFailedAttempts() {
        context.vaultHeaderDataStore.edit { p ->
            p[Keys.FAILED_PIN_ATTEMPTS] = 0
            p[Keys.COOLDOWN_ELAPSED_MS] = 0L
            p[Keys.COOLDOWN_EPOCH_MS] = 0L
        }
    }

    suspend fun setActiveProfileId(profileId: String) {
        context.vaultHeaderDataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = profileId }
    }

    suspend fun updateAutoLockSeconds(seconds: Int) {
        context.vaultHeaderDataStore.edit { it[Keys.AUTO_LOCK_SECONDS] = seconds }
    }

    suspend fun updateClipboardClearSeconds(seconds: Int) {
        context.vaultHeaderDataStore.edit { it[Keys.CLIPBOARD_CLEAR_SECONDS] = seconds }
    }

    suspend fun updateLastBackupEpoch(epochMs: Long) {
        context.vaultHeaderDataStore.edit { it[Keys.LAST_BACKUP_EPOCH_MS] = epochMs }
    }

    suspend fun updateLastDataModifiedEpoch(epochMs: Long) {
        context.vaultHeaderDataStore.edit { it[Keys.LAST_DATA_MODIFIED_EPOCH_MS] = epochMs }
    }

    suspend fun setLightTheme(light: Boolean) {
        context.vaultHeaderDataStore.edit { it[Keys.IS_LIGHT_THEME] = light }
    }

    suspend fun setLanguageCode(code: String) {
        context.vaultHeaderDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setBioPromptDismissed(dismissed: Boolean) {
        context.vaultHeaderDataStore.edit { it[Keys.BIO_PROMPT_DISMISSED] = dismissed }
    }

    suspend fun clearAll() {
        context.vaultHeaderDataStore.edit { it.clear() }
    }
}
