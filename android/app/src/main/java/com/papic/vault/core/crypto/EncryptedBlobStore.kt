package com.papic.vault.core.crypto

import android.content.Context
import java.io.File

/**
 * Stores document/photo attachments encrypted at rest in internal sandbox storage (`filesDir/vault_blobs`).
 * Every blob is encrypted with AES-256-GCM using a unique HKDF-SHA256 subkey bound to its blobId.
 */
class EncryptedBlobStore(private val context: Context) {

    private val blobDir: File
        get() = File(context.filesDir, "vault_blobs").apply { if (!exists()) mkdirs() }

    fun writeEncryptedBlob(blobId: String, plaintextBytes: ByteArray, dek: ByteArray): String {
        val sha256 = VaultCryptoEngine.sha256Hex(plaintextBytes)
        val blobKey = VaultCryptoEngine.deriveSubkey(dek, "PAPIC-BLOB-V1|$blobId")
        return try {
            val encrypted = VaultCryptoEngine.encryptAesGcm(
                plaintext = plaintextBytes,
                keyBytes = blobKey,
                aad = "PAPIC-BLOB-AAD-V1|$blobId".toByteArray(Charsets.UTF_8)
            )
            File(blobDir, "$blobId.bin").writeBytes(encrypted)
            sha256
        } finally {
            blobKey.fill(0)
        }
    }

    fun readDecryptedBlob(blobId: String, dek: ByteArray): ByteArray? {
        val file = File(blobDir, "$blobId.bin")
        if (!file.exists()) return null
        val blobKey = VaultCryptoEngine.deriveSubkey(dek, "PAPIC-BLOB-V1|$blobId")
        return try {
            VaultCryptoEngine.decryptAesGcm(
                ivAndCiphertext = file.readBytes(),
                keyBytes = blobKey,
                aad = "PAPIC-BLOB-AAD-V1|$blobId".toByteArray(Charsets.UTF_8)
            )
        } finally {
            blobKey.fill(0)
        }
    }

    fun deleteBlob(blobId: String) {
        val file = File(blobDir, "$blobId.bin")
        if (file.exists()) file.delete()
    }

    fun deleteAllBlobs() {
        blobDir.listFiles()?.forEach { it.delete() }
    }
}
