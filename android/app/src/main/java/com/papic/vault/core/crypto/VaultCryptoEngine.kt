package com.papic.vault.core.crypto

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import org.bouncycastle.crypto.digests.SHA256Digest
import org.bouncycastle.crypto.generators.Argon2BytesGenerator
import org.bouncycastle.crypto.generators.HKDFBytesGenerator
import org.bouncycastle.crypto.params.Argon2Parameters
import org.bouncycastle.crypto.params.HKDFParameters
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Core cryptographic engine for PAPIC Vault:
 * - Random 256-bit DEK generation via SecureRandom
 * - Argon2id KDF (RFC 9106) for PIN and 12-word Recovery Phrase
 * - HKDF-SHA256 (RFC 5869) domain-separated subkeys (SQLCipher DB, Field AEAD, Blobs, Backups)
 * - AES-256-GCM authenticated encryption with 96-bit random IV, 128-bit auth tag, and AAD binding
 * - Hardware-backed Android Keystore (TEE/StrongBox) keys for PIN hardware binding & BiometricPrompt CryptoObject
 */
object VaultCryptoEngine {

    const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    const val PIN_HW_KEY_ALIAS = "papic_vault_pin_hw_v1"
    const val BIO_HW_KEY_ALIAS = "papic_vault_bio_hw_v1"

    const val ARGON2_MEMORY_KIB = 65536 // 64 MiB
    const val ARGON2_ITERATIONS = 3
    const val ARGON2_PARALLELISM = 2

    private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_IV_BYTES = 12
    private const val GCM_TAG_BITS = 128

    private val secureRandom = SecureRandom()

    fun generateRandomBytes(length: Int): ByteArray = ByteArray(length).also { secureRandom.nextBytes(it) }

    fun generateDek(): ByteArray = generateRandomBytes(32)

    fun generateSalt(): ByteArray = generateRandomBytes(32)

    fun generateIv(): ByteArray = generateRandomBytes(GCM_IV_BYTES)

    fun toBase64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    fun fromBase64(b64: String): ByteArray = Base64.getDecoder().decode(b64)

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * Derives a 32-byte key from a secret (PIN or BIP39 phrase) using Argon2id.
     */
    fun deriveArgon2id(
        secretUtf8: ByteArray,
        salt: ByteArray,
        memoryKiB: Int = ARGON2_MEMORY_KIB,
        iterations: Int = ARGON2_ITERATIONS,
        parallelism: Int = ARGON2_PARALLELISM
    ): ByteArray {
        val params = Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
            .withVersion(Argon2Parameters.ARGON2_VERSION_13)
            .withMemoryAsKB(memoryKiB)
            .withIterations(iterations)
            .withParallelism(parallelism)
            .withSalt(salt)
            .build()
        val generator = Argon2BytesGenerator()
        generator.init(params)
        val out = ByteArray(32)
        generator.generateBytes(secretUtf8, out, 0, out.size)
        return out
    }

    /**
     * Derives domain-separated 32-byte subkey from the Vault DEK via HKDF-SHA256.
     */
    fun deriveSubkey(dek: ByteArray, info: String, salt: ByteArray? = null): ByteArray {
        val hkdf = HKDFBytesGenerator(SHA256Digest())
        hkdf.init(HKDFParameters(dek, salt, info.toByteArray(Charsets.UTF_8)))
        val out = ByteArray(32)
        hkdf.generateBytes(out, 0, out.size)
        return out
    }

    /**
     * AES-256-GCM encryption returning [12-byte IV || ciphertext+16-byte tag].
     */
    fun encryptAesGcm(plaintext: ByteArray, keyBytes: ByteArray, aad: ByteArray? = null): ByteArray {
        val iv = generateIv()
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        val keySpec = SecretKeySpec(keyBytes, "AES")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
        if (aad != null && aad.isNotEmpty()) cipher.updateAAD(aad)
        val ciphertext = cipher.doFinal(plaintext)
        return ByteArray(iv.size + ciphertext.size).apply {
            System.arraycopy(iv, 0, this, 0, iv.size)
            System.arraycopy(ciphertext, 0, this, iv.size, ciphertext.size)
        }
    }

    /**
     * AES-256-GCM decryption for payloads formatted as [12-byte IV || ciphertext+16-byte tag].
     */
    fun decryptAesGcm(ivAndCiphertext: ByteArray, keyBytes: ByteArray, aad: ByteArray? = null): ByteArray {
        require(ivAndCiphertext.size >= GCM_IV_BYTES + 16) { "Ciphertext truncated or invalid" }
        val iv = ivAndCiphertext.copyOfRange(0, GCM_IV_BYTES)
        val ciphertext = ivAndCiphertext.copyOfRange(GCM_IV_BYTES, ivAndCiphertext.size)
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        val keySpec = SecretKeySpec(keyBytes, "AES")
        cipher.init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
        if (aad != null && aad.isNotEmpty()) cipher.updateAAD(aad)
        return cipher.doFinal(ciphertext)
    }

    fun encryptStringField(plaintext: String, dek: ByteArray, aadContext: String): ByteArray {
        val fieldKey = deriveSubkey(dek, "PAPIC-FIELD-AEAD-V1")
        return try {
            encryptAesGcm(
                plaintext = plaintext.toByteArray(Charsets.UTF_8),
                keyBytes = fieldKey,
                aad = aadContext.toByteArray(Charsets.UTF_8)
            )
        } finally {
            fieldKey.fill(0)
        }
    }

    fun decryptStringField(blob: ByteArray, dek: ByteArray, aadContext: String): String {
        val fieldKey = deriveSubkey(dek, "PAPIC-FIELD-AEAD-V1")
        return try {
            String(
                decryptAesGcm(blob, fieldKey, aadContext.toByteArray(Charsets.UTF_8)),
                Charsets.UTF_8
            )
        } finally {
            fieldKey.fill(0)
        }
    }

    // =========================================================================
    // Android Keystore: Hardware-Backed PIN Binding & BiometricPrompt Key
    // =========================================================================

    fun getOrCreatePinHardwareKey(): SecretKey {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        (ks.getKey(PIN_HW_KEY_ALIAS, null) as? SecretKey)?.let { return it }

        fun buildSpec(strongBox: Boolean): KeyGenParameterSpec {
            val builder = KeyGenParameterSpec.Builder(
                PIN_HW_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
            if (strongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                builder.setIsStrongBoxBacked(true)
            }
            return builder.build()
        }

        val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        return try {
            kg.init(buildSpec(strongBox = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P))
            kg.generateKey()
        } catch (_: StrongBoxUnavailableException) {
            kg.init(buildSpec(strongBox = false))
            kg.generateKey()
        } catch (_: Exception) {
            kg.init(buildSpec(strongBox = false))
            kg.generateKey()
        }
    }

    /**
     * Wraps DEK for Slot A (PIN):
     * Layer 1: AES-256-GCM with Argon2id(PIN, pinSalt)
     * Layer 2: Hardware-backed Android Keystore AES-256-GCM (prevents offline GPU PIN brute-force)
     */
    fun wrapDekWithPinHardwareBound(dek: ByteArray, pin: String, pinSalt: ByteArray, vaultUuid: String): ByteArray {
        val pinBytes = pin.toByteArray(Charsets.UTF_8)
        val kekPin = deriveArgon2id(pinBytes, pinSalt)
        return try {
            val aad = "PAPIC-PIN-SLOT-V1|$vaultUuid".toByteArray(Charsets.UTF_8)
            val innerWrapped = encryptAesGcm(dek, kekPin, aad)
            val hwKey = getOrCreatePinHardwareKey()
            val hwCipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            hwCipher.init(Cipher.ENCRYPT_MODE, hwKey)
            hwCipher.updateAAD(aad)
            val hwIv = hwCipher.iv
            val hwCt = hwCipher.doFinal(innerWrapped)
            ByteArray(hwIv.size + hwCt.size).apply {
                System.arraycopy(hwIv, 0, this, 0, hwIv.size)
                System.arraycopy(hwCt, 0, this, hwIv.size, hwCt.size)
            }
        } finally {
            pinBytes.fill(0)
            kekPin.fill(0)
        }
    }

    /**
     * Unwraps DEK from Slot A (PIN). Throws AEADBadTagException if PIN is wrong.
     */
    fun unwrapDekWithPinHardwareBound(wrappedBlob: ByteArray, pin: String, pinSalt: ByteArray, vaultUuid: String): ByteArray {
        require(wrappedBlob.size > GCM_IV_BYTES + 16) { "Invalid PIN slot blob" }
        val aad = "PAPIC-PIN-SLOT-V1|$vaultUuid".toByteArray(Charsets.UTF_8)
        val hwIv = wrappedBlob.copyOfRange(0, GCM_IV_BYTES)
        val hwCt = wrappedBlob.copyOfRange(GCM_IV_BYTES, wrappedBlob.size)
        val hwKey = getOrCreatePinHardwareKey()
        val hwCipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        hwCipher.init(Cipher.DECRYPT_MODE, hwKey, GCMParameterSpec(GCM_TAG_BITS, hwIv))
        hwCipher.updateAAD(aad)
        val innerWrapped = hwCipher.doFinal(hwCt)

        val pinBytes = pin.toByteArray(Charsets.UTF_8)
        val kekPin = deriveArgon2id(pinBytes, pinSalt)
        return try {
            decryptAesGcm(innerWrapped, kekPin, aad)
        } finally {
            pinBytes.fill(0)
            kekPin.fill(0)
        }
    }

    /**
     * Wraps DEK for Slot C (12-word BIP39 Recovery Phrase).
     */
    fun wrapDekWithRecoveryPhrase(dek: ByteArray, normalizedPhrase: String, recoverySalt: ByteArray, vaultUuid: String): ByteArray {
        val phraseBytes = normalizedPhrase.toByteArray(Charsets.UTF_8)
        val rkek = deriveArgon2id(phraseBytes, recoverySalt)
        return try {
            val aad = "PAPIC-RECOVERY-SLOT-V1|$vaultUuid".toByteArray(Charsets.UTF_8)
            encryptAesGcm(dek, rkek, aad)
        } finally {
            phraseBytes.fill(0)
            rkek.fill(0)
        }
    }

    /**
     * Unwraps DEK from Slot C using the 12-word Recovery Phrase.
     */
    fun unwrapDekWithRecoveryPhrase(
        wrappedBlob: ByteArray,
        normalizedPhrase: String,
        recoverySalt: ByteArray,
        vaultUuid: String,
        memoryKiB: Int = ARGON2_MEMORY_KIB,
        iterations: Int = ARGON2_ITERATIONS,
        parallelism: Int = ARGON2_PARALLELISM
    ): ByteArray {
        val phraseBytes = normalizedPhrase.toByteArray(Charsets.UTF_8)
        val rkek = deriveArgon2id(phraseBytes, recoverySalt, memoryKiB, iterations, parallelism)
        return try {
            val aad = "PAPIC-RECOVERY-SLOT-V1|$vaultUuid".toByteArray(Charsets.UTF_8)
            decryptAesGcm(wrappedBlob, rkek, aad)
        } finally {
            phraseBytes.fill(0)
            rkek.fill(0)
        }
    }

    /**
     * Creates a fresh biometric-bound Android Keystore AES-256-GCM key invalidated on new biometric enrollment.
     */
    fun recreateBiometricKey(): SecretKey {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        if (ks.containsAlias(BIO_HW_KEY_ALIAS)) {
            ks.deleteEntry(BIO_HW_KEY_ALIAS)
        }
        val builder = KeyGenParameterSpec.Builder(
            BIO_HW_KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
        } else {
            @Suppress("DEPRECATION")
            builder.setUserAuthenticationValidityDurationSeconds(-1)
        }

        val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        kg.init(builder.build())
        return kg.generateKey()
    }

    fun getBiometricEncryptCipher(): Cipher {
        val key = recreateBiometricKey()
        return Cipher.getInstance(AES_GCM_TRANSFORMATION).apply {
            init(Cipher.ENCRYPT_MODE, key)
        }
    }

    /**
     * Initializes a decrypt cipher for [BiometricPrompt.CryptoObject].
     * Throws [KeyPermanentlyInvalidatedException] if new fingerprints were enrolled in OS settings.
     */
    fun getBiometricDecryptCipher(wrappedBlob: ByteArray): Cipher? {
        if (wrappedBlob.size <= GCM_IV_BYTES + 16) return null
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val key = ks.getKey(BIO_HW_KEY_ALIAS, null) as? SecretKey ?: return null
        val iv = wrappedBlob.copyOfRange(0, GCM_IV_BYTES)
        return Cipher.getInstance(AES_GCM_TRANSFORMATION).apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        }
    }

    fun wrapDekWithAuthenticatedBioCipher(dek: ByteArray, cipher: Cipher): ByteArray {
        val iv = cipher.iv
        val ct = cipher.doFinal(dek)
        return ByteArray(iv.size + ct.size).apply {
            System.arraycopy(iv, 0, this, 0, iv.size)
            System.arraycopy(ct, 0, this, iv.size, ct.size)
        }
    }

    fun unwrapDekWithAuthenticatedBioCipher(wrappedBlob: ByteArray, cipher: Cipher): ByteArray {
        val ct = wrappedBlob.copyOfRange(GCM_IV_BYTES, wrappedBlob.size)
        return cipher.doFinal(ct)
    }

    fun deleteAllHardwareKeys() {
        runCatching {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (ks.containsAlias(PIN_HW_KEY_ALIAS)) ks.deleteEntry(PIN_HW_KEY_ALIAS)
            if (ks.containsAlias(BIO_HW_KEY_ALIAS)) ks.deleteEntry(BIO_HW_KEY_ALIAS)
        }
    }

    /**
     * Generates a cryptographically secure password without modulo bias.
     */
    fun generatePassword(
        length: Int = 16,
        uppercase: Boolean = true,
        lowercase: Boolean = true,
        numbers: Boolean = true,
        symbols: Boolean = true
    ): String {
        val sbChars = StringBuilder()
        if (lowercase) sbChars.append("abcdefghijkmnopqrstuvwxyz")
        if (uppercase) sbChars.append("ABCDEFGHJKLMNPQRSTUVWXYZ")
        if (numbers) sbChars.append("23456789")
        if (symbols) sbChars.append("!@#\$%^&*()-_=+[]{}:;,.?")
        val pool = if (sbChars.isEmpty()) "abcdefghijkmnopqrstuvwxyz23456789" else sbChars.toString()
        val result = CharArray(length.coerceIn(8, 64))
        for (i in result.indices) {
            result[i] = pool[secureRandom.nextInt(pool.length)]
        }
        return String(result)
    }

    fun isWeakPin(pin: String): Boolean {
        if (pin.length != 6 || !pin.all { it.isDigit() }) return true
        if (pin.toSet().size == 1) return true // 000000..999999
        val weak = setOf("123456", "654321", "012345", "543210", "112233", "121212", "123123")
        return pin in weak
    }
}
