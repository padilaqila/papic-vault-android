package com.papic.vault.core.model

/**
 * Centralized input sanitization, validation, and duplicate-detection engine for PAPIC Vault.
 *
 * Defends against:
 * - Empty / whitespace-only submissions
 * - Control-character, null-byte (\u0000), and Unicode BiDi-override spoofing
 * - Dangerous URL schemes (javascript:, data:, vbscript:, file:)
 * - Oversized clipboard paste DoS / SQLite CursorWindow overflows
 * - Invalid structured formats (16-digit Card/NIK/KK, MM/YY expiry, CVV, Email, Phone)
 * - Duplicate credentials, custom fields, and profile names
 */
object VaultInputValidator {

    const val MAX_TITLE_LENGTH = 100
    const val MAX_SHORT_FIELD_LENGTH = 256
    const val MAX_SECRET_FIELD_LENGTH = 512
    const val MAX_MULTILINE_FIELD_LENGTH = 4000
    const val MAX_CUSTOM_LABEL_LENGTH = 40

    private val DANGEROUS_URI_SCHEMES = listOf("javascript:", "data:", "vbscript:", "file:")

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    /**
     * Strips null bytes, invisible ASCII control characters, and Unicode BiDi override characters
     * that can spoof text direction or corrupt display/exports.
     */
    fun stripDangerousControlChars(raw: String, allowNewlines: Boolean): String {
        if (raw.isEmpty()) return ""
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            val code = ch.code
            val isBidiOverride = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
            if (isBidiOverride || code == 0x00 || code == 0x7F) continue
            when (ch) {
                '\r' -> continue
                '\n' -> sb.append(if (allowNewlines) '\n' else ' ')
                '\t' -> sb.append(if (allowNewlines) '\t' else ' ')
                else -> if (code !in 0x01..0x1F) sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun sanitizeSingleLine(raw: String, maxLength: Int = MAX_SHORT_FIELD_LENGTH): String =
        stripDangerousControlChars(raw, allowNewlines = false).take(maxLength)

    fun sanitizeMultiline(raw: String, maxLength: Int = MAX_MULTILINE_FIELD_LENGTH): String =
        stripDangerousControlChars(raw, allowNewlines = true).take(maxLength)

    fun sanitizeFieldValue(fieldKey: String, fieldType: FieldType, tier: SensitivityTier, raw: String): String {
        val isMultiline = fieldType == FieldType.MULTILINE || fieldKey == "seed_phrase"
        return when (fieldKey) {
            "card_number", "nik", "kk_number" -> raw.filter { it.isDigit() }.take(16)
            "card_cvv" -> raw.filter { it.isDigit() }.take(4)
            "atm_pin", "tx_pin" -> raw.filter { it.isDigit() }.take(8)
            "account_number" -> raw.filter { it.isDigit() || it == '-' || it == ' ' }.take(24)
            "card_expiry" -> {
                val digits = raw.filter { it.isDigit() }.take(4)
                if (digits.length > 2) "${digits.substring(0, 2)}/${digits.substring(2)}" else digits
            }
            else -> if (isMultiline) {
                sanitizeMultiline(raw, MAX_MULTILINE_FIELD_LENGTH)
            } else {
                val limit = if (tier != SensitivityTier.STANDARD) MAX_SECRET_FIELD_LENGTH else MAX_SHORT_FIELD_LENGTH
                sanitizeSingleLine(raw, limit)
            }
        }
    }

    /**
     * Validates a single field and returns an error message (Indonesian), or null if valid.
     * Optional fields that are empty/blank are always valid.
     */
    fun validateField(
        fieldKey: String,
        fieldType: FieldType,
        value: String,
        isRequired: Boolean = false
    ): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) {
            return if (isRequired) "Kolom ini wajib diisi." else null
        }

        return when {
            fieldKey == "card_number" -> {
                val digits = trimmed.filter { it.isDigit() }
                if (digits.length != 16) "Nomor kartu wajib 16 digit (${digits.length}/16)." else null
            }

            fieldKey == "nik" -> {
                val digits = trimmed.filter { it.isDigit() }
                if (digits.length != 16) "NIK wajib 16 digit (${digits.length}/16)." else null
            }

            fieldKey == "kk_number" -> {
                val digits = trimmed.filter { it.isDigit() }
                if (digits.length != 16) "Nomor KK wajib 16 digit (${digits.length}/16)." else null
            }

            fieldKey == "card_expiry" -> {
                val digits = trimmed.filter { it.isDigit() }
                if (digits.length != 4) {
                    "Masa berlaku wajib format MM/YY (contoh: 08/29)."
                } else {
                    val month = digits.substring(0, 2).toIntOrNull() ?: 0
                    if (month !in 1..12) "Bulan masa berlaku tidak valid (01–12)." else null
                }
            }

            fieldKey == "card_cvv" -> {
                val digits = trimmed.filter { it.isDigit() }
                if (digits.length !in 3..4) "Kode CVV/CVC wajib 3 atau 4 digit." else null
            }

            fieldKey == "email" || fieldKey == "recovery_email" -> {
                // Only enforce strict email format for dedicated email/recovery_email fields when '@' is present or required
                if (fieldKey == "recovery_email" || isRequired || trimmed.contains("@")) {
                    if (!EMAIL_REGEX.matches(trimmed)) "Format email tidak valid (contoh: nama@gmail.com)." else null
                } else null
            }

            fieldKey == "phone" || fieldKey == "phone_primary" -> {
                val digits = trimmed.filter { it.isDigit() }
                if (digits.length < 6) "Nomor telepon terlalu pendek (minimal 6 digit)." else null
            }

            fieldType == FieldType.URL || fieldKey == "website" -> {
                val lower = trimmed.lowercase()
                if (DANGEROUS_URI_SCHEMES.any { lower.startsWith(it) }) {
                    "Skema URL tidak diizinkan demi keamanan."
                } else null
            }

            else -> null
        }
    }

    /**
     * Normalizes strings for case-insensitive, whitespace-collapsed duplicate comparisons.
     */
    fun normalizeForComparison(raw: String): String =
        sanitizeSingleLine(raw, MAX_SHORT_FIELD_LENGTH)
            .trim()
            .replace(Regex("\\s+"), " ")
            .lowercase()

    /**
     * Returns true if a candidate credential matches an existing credential in the same profile
     * (same category + same normalized title, or same category + same normalized primary subtitle).
     */
    fun isDuplicateCredential(
        candidateTitle: String,
        candidateCategory: String,
        candidateSubtitle: String,
        existingTitle: String,
        existingCategory: String,
        existingSubtitle: String
    ): Boolean {
        if (candidateCategory != existingCategory) return false
        val normTitle = normalizeForComparison(candidateTitle)
        val normExistingTitle = normalizeForComparison(existingTitle)
        if (normTitle.isNotEmpty() && normTitle == normExistingTitle) return true

        val normSub = normalizeForComparison(candidateSubtitle)
        val normExistingSub = normalizeForComparison(existingSubtitle)
        if (normSub.length >= 4 && !normSub.startsWith("••") && normSub == normExistingSub) return true

        return false
    }
}
