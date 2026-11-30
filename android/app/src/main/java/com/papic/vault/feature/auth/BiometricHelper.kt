package com.papic.vault.feature.auth

import android.content.Context
import android.security.keystore.KeyPermanentlyInvalidatedException
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.papic.vault.core.crypto.VaultCryptoEngine
import javax.crypto.Cipher

object BiometricHelper {

    fun isStrongBiometricAvailable(context: Context): Boolean {
        val manager = BiometricManager.from(context)
        return manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS
    }

    fun promptEnrollBiometric(
        activity: FragmentActivity,
        onSuccess: (Cipher) -> Unit,
        onError: (String) -> Unit
    ) {
        val cipher = try {
            VaultCryptoEngine.getBiometricEncryptCipher()
        } catch (e: Exception) {
            onError("Gagal menyiapkan kunci perangkat keras biometrik: ${e.message}")
            return
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val authedCipher = result.cryptoObject?.cipher
                    if (authedCipher != null) onSuccess(authedCipher)
                    else onError("Objek kriptografi biometrik tidak tersedia.")
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON && errorCode != BiometricPrompt.ERROR_USER_CANCELED) {
                        onError(errString.toString())
                    }
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Aktifkan Biometrik PAPIC Vault")
            .setSubtitle("Gunakan sidik jari atau wajah untuk membuka brankas lebih cepat")
            .setNegativeButtonText("Batal")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(info, BiometricPrompt.CryptoObject(cipher))
    }

    fun promptUnlockBiometric(
        activity: FragmentActivity,
        bioWrappedDekB64: String,
        onSuccess: (Cipher) -> Unit,
        onKeyInvalidated: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cipher = try {
            val blob = VaultCryptoEngine.fromBase64(bioWrappedDekB64)
            VaultCryptoEngine.getBiometricDecryptCipher(blob)
        } catch (_: KeyPermanentlyInvalidatedException) {
            onKeyInvalidated()
            return
        } catch (_: Exception) {
            onKeyInvalidated()
            return
        }

        if (cipher == null) {
            onKeyInvalidated()
            return
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val authedCipher = result.cryptoObject?.cipher
                    if (authedCipher != null) onSuccess(authedCipher)
                    else onError("Gagal memverifikasi kunci biometrik.")
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON && errorCode != BiometricPrompt.ERROR_USER_CANCELED) {
                        onError(errString.toString())
                    }
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Buka PAPIC Vault")
            .setSubtitle("Verifikasi biometrik untuk membuka kunci brankas")
            .setNegativeButtonText("Gunakan PIN")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(info, BiometricPrompt.CryptoObject(cipher))
    }

    fun promptSimpleReauth(
        activity: FragmentActivity,
        title: String = "Verifikasi Identitas",
        subtitle: String = "Diperlukan untuk mengakses data sangat rahasia",
        onSuccess: () -> Unit,
        onFallbackPin: () -> Unit
    ) {
        if (!isStrongBiometricAvailable(activity)) {
            onFallbackPin()
            return
        }
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onFallbackPin()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Gunakan PIN")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()
        prompt.authenticate(info)
    }
}
