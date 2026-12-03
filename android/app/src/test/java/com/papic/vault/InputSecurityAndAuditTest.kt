package com.papic.vault

import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.model.CredentialCategory
import com.papic.vault.core.model.CredentialTemplates
import com.papic.vault.core.model.FieldType
import com.papic.vault.core.model.SensitivityTier
import com.papic.vault.core.model.VaultInputValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputSecurityAndAuditTest {

    @Test
    fun emptyAndWhitespaceInputs_areRejectedWhenRequired_andAllowedWhenOptional() {
        assertNotNull(VaultInputValidator.validateField("bank_name", FieldType.TEXT, "", isRequired = true))
        assertNotNull(VaultInputValidator.validateField("bank_name", FieldType.TEXT, "   \t  ", isRequired = true))
        assertNull(VaultInputValidator.validateField("notes", FieldType.MULTILINE, "   ", isRequired = false))
    }

    @Test
    fun dangerousControlChars_nullBytes_andBidiOverrides_areStripped() {
        val malicious = "BCA\u0000\u0007\u202Eekaf\n\rMobile"
        val cleanSingle = VaultInputValidator.sanitizeSingleLine(malicious)
        assertFalse(cleanSingle.contains('\u0000'))
        assertFalse(cleanSingle.contains('\u202E'))
        assertFalse(cleanSingle.contains('\n'))
        assertEquals("BCAekaf Mobile", cleanSingle)

        val cleanMulti = VaultInputValidator.sanitizeMultiline("Line1\u0000\nLine2\u202E")
        assertEquals("Line1\nLine2", cleanMulti)
    }

    @Test
    fun oversizedPaste_isSafelyBounded() {
        val huge = "A".repeat(100_000)
        val cleanShort = VaultInputValidator.sanitizeFieldValue("username", FieldType.TEXT, SensitivityTier.STANDARD, huge)
        val cleanSecret = VaultInputValidator.sanitizeFieldValue("password", FieldType.SECRET, SensitivityTier.MASKED, huge)
        val cleanMulti = VaultInputValidator.sanitizeFieldValue("notes", FieldType.MULTILINE, SensitivityTier.STANDARD, huge)

        assertEquals(VaultInputValidator.MAX_SHORT_FIELD_LENGTH, cleanShort.length)
        assertEquals(VaultInputValidator.MAX_SECRET_FIELD_LENGTH, cleanSecret.length)
        assertEquals(VaultInputValidator.MAX_MULTILINE_FIELD_LENGTH, cleanMulti.length)
    }

    @Test
    fun injectionPayloads_areBlockedForUrlSchemes_andSafeInAesGcm() {
        assertNotNull(VaultInputValidator.validateField("website", FieldType.URL, "javascript:alert(1)"))
        assertNotNull(VaultInputValidator.validateField("website", FieldType.URL, "DATA:text/html,<script>alert(1)</script>"))
        assertNotNull(VaultInputValidator.validateField("website", FieldType.URL, "file:///etc/passwd"))
        assertNull(VaultInputValidator.validateField("website", FieldType.URL, "https://github.com"))

        // SQLi / XSS strings in password/notes are stored as opaque UTF-8 encrypted bytes without crashing
        val dek = VaultCryptoEngine.generateDek()
        val sqli = "'; DROP TABLE credentials; -- <script>alert('xss')</script>"
        val ct = VaultCryptoEngine.encryptStringField(sqli, dek, "FIELD|p1|c1|password")
        assertEquals(sqli, VaultCryptoEngine.decryptStringField(ct, dek, "FIELD|p1|c1|password"))

        // Empty plaintext AES-GCM round-trip must not throw
        val emptyCt = VaultCryptoEngine.encryptStringField("", dek, "FIELD|p1|c1|empty")
        assertEquals("", VaultCryptoEngine.decryptStringField(emptyCt, dek, "FIELD|p1|c1|empty"))
    }

    @Test
    fun structuredFormats_cardExpiryCvvEmailPhone_areValidatedStrictly() {
        assertNotNull(VaultInputValidator.validateField("card_number", FieldType.NUMBER, "12345678"))
        assertNull(VaultInputValidator.validateField("card_number", FieldType.NUMBER, "4532123456789012"))

        assertNotNull(VaultInputValidator.validateField("card_expiry", FieldType.TEXT, "00/29"))
        assertNotNull(VaultInputValidator.validateField("card_expiry", FieldType.TEXT, "13/29"))
        assertNotNull(VaultInputValidator.validateField("card_expiry", FieldType.TEXT, "08"))
        assertNull(VaultInputValidator.validateField("card_expiry", FieldType.TEXT, "08/29"))

        assertNotNull(VaultInputValidator.validateField("card_cvv", FieldType.CRITICAL_SECRET, "12"))
        assertNull(VaultInputValidator.validateField("card_cvv", FieldType.CRITICAL_SECRET, "123"))
        assertNull(VaultInputValidator.validateField("card_cvv", FieldType.CRITICAL_SECRET, "1234"))

        assertNotNull(VaultInputValidator.validateField("email", FieldType.TEXT, "bukan-email", isRequired = true))
        assertNotNull(VaultInputValidator.validateField("recovery_email", FieldType.TEXT, "bad@"))
        assertNull(VaultInputValidator.validateField("email", FieldType.TEXT, "user@gmail.com", isRequired = true))

        assertNotNull(VaultInputValidator.validateField("phone", FieldType.TEXT, "123"))
        assertNull(VaultInputValidator.validateField("phone", FieldType.TEXT, "+62 812-3456-7890"))
    }

    @Test
    fun duplicateCredentialDetection_catchesCaseAndWhitespaceDuplicates() {
        assertTrue(
            VaultInputValidator.isDuplicateCredential(
                candidateTitle = "  bca  · 8821 ",
                candidateCategory = CredentialCategory.BANK.name,
                candidateSubtitle = "•••• •••• 8821",
                existingTitle = "BCA · 8821",
                existingCategory = CredentialCategory.BANK.name,
                existingSubtitle = "•••• •••• 8821"
            )
        )

        // Same email in EMAIL category even with custom alias -> flagged as duplicate
        assertTrue(
            VaultInputValidator.isDuplicateCredential(
                candidateTitle = "Email Kantor",
                candidateCategory = CredentialCategory.EMAIL.name,
                candidateSubtitle = "budi@gmail.com",
                existingTitle = "Gmail · budi",
                existingCategory = CredentialCategory.EMAIL.name,
                existingSubtitle = "BUDI@gmail.com"
            )
        )

        // Different category -> NOT duplicate
        assertFalse(
            VaultInputValidator.isDuplicateCredential(
                candidateTitle = "BCA",
                candidateCategory = CredentialCategory.CARD.name,
                candidateSubtitle = "•••• 8821",
                existingTitle = "BCA",
                existingCategory = CredentialCategory.BANK.name,
                existingSubtitle = "•••• 8821"
            )
        )
    }

    @Test
    fun smartAutoTitle_eliminatesDoubleInputCleanly() {
        assertEquals("BCA · 8821", CredentialTemplates.deriveSmartTitle(CredentialCategory.BANK, mapOf("bank_name" to "BCA", "account_number" to "1234568821")))
        assertEquals("Gmail · budi", CredentialTemplates.deriveSmartTitle(CredentialCategory.EMAIL, mapOf("email" to "budi@gmail.com")))
        assertEquals("Instagram · @papic", CredentialTemplates.deriveSmartTitle(CredentialCategory.SOCIAL_MEDIA, mapOf("platform" to "Instagram", "username" to "papic")))
        assertEquals("KTP · Budi", CredentialTemplates.deriveSmartTitle(CredentialCategory.IDENTITY, mapOf("doc_type" to "KTP", "full_name" to "Budi")))
    }
}
