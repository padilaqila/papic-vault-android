package com.papic.vault

import com.papic.vault.core.crypto.Bip39MnemonicEngine
import com.papic.vault.core.crypto.VaultCryptoEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CryptoAndBip39Test {

    private fun loadWordlist(): List<String> {
        val file = File("src/main/res/raw/bip39_english.txt")
        return file.readLines().map { it.trim() }.filter { it.isNotEmpty() }
    }

    @Test
    fun bip39_officialVectorZeroEntropy_matchesStandard() {
        val engine = Bip39MnemonicEngine(loadWordlist())
        // Official BIP39 test vector: 16 bytes of 0x00 -> 11x "abandon" + "about"
        val words = engine.entropyToMnemonic(ByteArray(16) { 0 })
        assertEquals(
            listOf("abandon", "abandon", "abandon", "abandon", "abandon", "abandon", "abandon", "abandon", "abandon", "abandon", "abandon", "about"),
            words
        )
        assertTrue(engine.validate(words) is Bip39MnemonicEngine.ValidationResult.Valid)
    }

    @Test
    fun bip39_detectsInvalidChecksum_andUnknownWord() {
        val engine = Bip39MnemonicEngine(loadWordlist())
        val valid = engine.generate12Words()
        assertEquals(12, valid.size)
        assertTrue(engine.validate(valid) is Bip39MnemonicEngine.ValidationResult.Valid)

        // Corrupt last word deterministically with a guaranteed-invalid checksum word
        val deterministicValid = listOf(
            "abandon", "abandon", "abandon", "abandon", "abandon", "abandon",
            "abandon", "abandon", "abandon", "abandon", "abandon", "about"
        )
        assertTrue(engine.validate(deterministicValid) is Bip39MnemonicEngine.ValidationResult.Valid)
        val tampered = deterministicValid.toMutableList().apply { this[11] = "abandon" }
        assertTrue(engine.validate(tampered) is Bip39MnemonicEngine.ValidationResult.InvalidChecksum)

        // Unknown word
        val unknown = valid.toMutableList()
        unknown[0] = "notabip39word"
        assertTrue(engine.validate(unknown) is Bip39MnemonicEngine.ValidationResult.UnknownWords)
    }

    @Test
    fun aesGcm_andAadTamperDetection_workCorrectly() {
        val dek = VaultCryptoEngine.generateDek()
        val ct = VaultCryptoEngine.encryptStringField("super-secret-seed-phrase", dek, "FIELD|prof1|cred1|seed_phrase")
        val pt = VaultCryptoEngine.decryptStringField(ct, dek, "FIELD|prof1|cred1|seed_phrase")
        assertEquals("super-secret-seed-phrase", pt)

        // Cross-profile AAD tamper must fail
        val tamperedRes = runCatching {
            VaultCryptoEngine.decryptStringField(ct, dek, "FIELD|prof2|cred1|seed_phrase")
        }
        assertTrue(tamperedRes.isFailure)
    }

    @Test
    fun argon2id_recoverySlotWrapAndUnwrap_roundTripsDek() {
        val dek = VaultCryptoEngine.generateDek()
        val salt = VaultCryptoEngine.generateSalt()
        val phrase = "abandon abandon abandon abandon abandon abandon abandon abandon abandon abandon abandon about"
        val wrapped = VaultCryptoEngine.wrapDekWithRecoveryPhrase(dek, phrase, salt, "vault-test-1")
        val unwrapped = VaultCryptoEngine.unwrapDekWithRecoveryPhrase(wrapped, phrase, salt, "vault-test-1")
        assertTrue(dek.contentEquals(unwrapped))

        // Wrong phrase must fail
        val wrong = runCatching {
            VaultCryptoEngine.unwrapDekWithRecoveryPhrase(wrapped, "wrong phrase", salt, "vault-test-1")
        }
        assertTrue(wrong.isFailure)
    }

    @Test
    fun passwordGenerator_andWeakPinChecks() {
        val p1 = VaultCryptoEngine.generatePassword(20)
        val p2 = VaultCryptoEngine.generatePassword(20)
        assertEquals(20, p1.length)
        assertNotEquals(p1, p2)

        assertTrue(VaultCryptoEngine.isWeakPin("123456"))
        assertTrue(VaultCryptoEngine.isWeakPin("111111"))
        assertFalse(VaultCryptoEngine.isWeakPin("482917"))
    }
}
