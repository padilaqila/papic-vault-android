package com.papic.vault.core.crypto

import android.content.Context
import com.papic.vault.R
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.Normalizer

/**
 * Standard BIP39 12-word mnemonic engine (128-bit CSPRNG entropy + 4-bit SHA-256 checksum = 132 bits).
 * Note: BIP39 is strictly an entropy-to-word encoding + typo-detection checksum standard;
 * key derivation (Argon2id) and encryption (AES-256-GCM) are handled by [VaultCryptoEngine].
 */
class Bip39MnemonicEngine(private val wordList: List<String>) {

    private val wordToIndex: Map<String, Int> = wordList
        .mapIndexed { idx, w -> w to idx }
        .toMap()

    init {
        require(wordList.size == 2048) { "BIP39 wordlist must contain exactly 2048 words, got ${wordList.size}" }
    }

    /**
     * Generates a cryptographically secure 12-word BIP39 mnemonic with valid 4-bit SHA-256 checksum.
     */
    fun generate12Words(secureRandom: SecureRandom = SecureRandom()): List<String> {
        val entropy = ByteArray(16) // 128 bits
        secureRandom.nextBytes(entropy)
        return try {
            entropyToMnemonic(entropy)
        } finally {
            entropy.fill(0)
        }
    }

    fun entropyToMnemonic(entropy: ByteArray): List<String> {
        require(entropy.size == 16) { "12-word BIP39 requires exactly 16 bytes (128 bits) of entropy" }
        val hash = MessageDigest.getInstance("SHA-256").digest(entropy)
        val checksumBits = (hash[0].toInt() and 0xF0) ushr 4 // top 4 bits

        // Convert 128 entropy bits + 4 checksum bits = 132 bits into 12 x 11-bit indices
        val bits = BooleanArray(132)
        for (i in 0 until 16) {
            val b = entropy[i].toInt() and 0xFF
            for (bit in 0 until 8) {
                bits[i * 8 + bit] = ((b ushr (7 - bit)) and 1) == 1
            }
        }
        for (bit in 0 until 4) {
            bits[128 + bit] = ((checksumBits ushr (3 - bit)) and 1) == 1
        }

        val words = ArrayList<String>(12)
        for (wordIdx in 0 until 12) {
            var index = 0
            for (bit in 0 until 11) {
                index = (index shl 1) or if (bits[wordIdx * 11 + bit]) 1 else 0
            }
            words.add(wordList[index])
        }
        bits.fill(false)
        return words
    }

    sealed interface ValidationResult {
        data class Valid(val normalizedWords: List<String>) : ValidationResult
        data class InvalidWordCount(val actual: Int) : ValidationResult
        data class UnknownWords(val invalidPositions: List<Int>) : ValidationResult
        data object InvalidChecksum : ValidationResult
    }

    /**
     * Validates word count, BIP39 dictionary membership, and 4-bit SHA-256 checksum.
     */
    fun validate(rawWords: List<String>): ValidationResult {
        val cleaned = rawWords.map { normalizeWord(it) }.filter { it.isNotEmpty() }
        if (cleaned.size != 12) return ValidationResult.InvalidWordCount(cleaned.size)

        val unknownPositions = mutableListOf<Int>()
        val indices = IntArray(12)
        for (i in 0 until 12) {
            val idx = wordToIndex[cleaned[i]]
            if (idx == null) {
                unknownPositions.add(i)
            } else {
                indices[i] = idx
            }
        }
        if (unknownPositions.isNotEmpty()) return ValidationResult.UnknownWords(unknownPositions)

        val bits = BooleanArray(132)
        for (i in 0 until 12) {
            val idx = indices[i]
            for (bit in 0 until 11) {
                bits[i * 11 + bit] = ((idx ushr (10 - bit)) and 1) == 1
            }
        }

        val entropy = ByteArray(16)
        for (i in 0 until 16) {
            var b = 0
            for (bit in 0 until 8) {
                b = (b shl 1) or if (bits[i * 8 + bit]) 1 else 0
            }
            entropy[i] = b.toByte()
        }

        var providedChecksum = 0
        for (bit in 0 until 4) {
            providedChecksum = (providedChecksum shl 1) or if (bits[128 + bit]) 1 else 0
        }

        val expectedHash = MessageDigest.getInstance("SHA-256").digest(entropy)
        val expectedChecksum = (expectedHash[0].toInt() and 0xF0) ushr 4

        entropy.fill(0)
        bits.fill(false)
        indices.fill(0)

        return if (providedChecksum == expectedChecksum) {
            ValidationResult.Valid(cleaned)
        } else {
            ValidationResult.InvalidChecksum
        }
    }

    fun normalizeWord(word: String): String =
        Normalizer.normalize(word.trim().lowercase(), Normalizer.Form.NFKD)

    fun normalizePhrase(words: List<String>): String =
        words.joinToString(" ") { normalizeWord(it) }

    fun suggestWords(prefix: String, limit: Int = 5): List<String> {
        val norm = normalizeWord(prefix)
        if (norm.length < 2) return emptyList()
        return wordList.asSequence().filter { it.startsWith(norm) }.take(limit).toList()
    }

    fun isKnownWord(word: String): Boolean = wordToIndex.containsKey(normalizeWord(word))

    companion object {
        fun fromContext(context: Context): Bip39MnemonicEngine {
            val words = context.resources.openRawResource(R.raw.bip39_english)
                .bufferedReader(Charsets.UTF_8)
                .useLines { seq -> seq.map { it.trim() }.filter { it.isNotEmpty() }.toList() }
            return Bip39MnemonicEngine(words)
        }
    }
}
