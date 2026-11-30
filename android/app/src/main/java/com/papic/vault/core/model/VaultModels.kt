package com.papic.vault.core.model

import kotlinx.serialization.Serializable

enum class CredentialCategory(val label: String, val shortLabel: String) {
    LOGIN("Akun & Login", "Akun"),
    CARD("Kartu Debit & Kredit", "Kartu"),
    BANK("Rekening Bank", "Bank"),
    IDENTITY("Identitas Pribadi", "Identitas"),
    CRYPTO("Kripto & Wallet", "Kripto"),
    PERSONAL_INFO("Info Pribadi", "Pribadi"),
    CUSTOM("Rekaman Kustom", "Kustom")
}

enum class FieldType(val label: String) {
    TEXT("Teks"),
    SECRET("Rahasia"),
    CRITICAL_SECRET("Sangat Rahasia"),
    MULTILINE("Multi-baris"),
    NUMBER("Angka"),
    DATE("Tanggal"),
    URL("Website / URL")
}

enum class SensitivityTier {
    STANDARD, // Visible directly
    MASKED,   // Masked by default, 1-tap eye-toggle reveals
    CRITICAL  // Masked by default, high-sensitivity badge
}

data class FieldTemplate(
    val key: String,
    val label: String,
    val placeholder: String,
    val fieldType: FieldType,
    val tier: SensitivityTier,
    val isAdvanced: Boolean = false
)

object CredentialTemplates {
    val NOTE_CATEGORIES = listOf(
        "Umum", "Keluarga", "Kesehatan & Medis", "Properti & Aset", "Pekerjaan", "Darurat"
    )

    fun fieldsFor(category: CredentialCategory): List<FieldTemplate> = when (category) {
        CredentialCategory.LOGIN -> listOf(
            FieldTemplate("email", "Email / Username", "nama@gmail.com atau username", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("password", "Kata Sandi", "Masukkan atau acak sandi", FieldType.SECRET, SensitivityTier.MASKED, isAdvanced = false),
            // Advanced fields hidden behind expandable button to keep UI super simple
            FieldTemplate("username", "Username Alternatif / ID", "Opsional bila berbeda dari email", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("website", "Website / Aplikasi", "https://...", FieldType.URL, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("two_fa", "Kunci 2FA / Authenticator", "Secret key atau metode 2FA", FieldType.CRITICAL_SECRET, SensitivityTier.CRITICAL, isAdvanced = true),
            FieldTemplate("recovery_info", "Kode Pemulihan (Recovery Codes)", "Backup codes atau email cadangan", FieldType.CRITICAL_SECRET, SensitivityTier.CRITICAL, isAdvanced = true),
            FieldTemplate("notes", "Catatan Tambahan", "Pertanyaan keamanan atau catatan lain", FieldType.MULTILINE, SensitivityTier.STANDARD, isAdvanced = true)
        )

        CredentialCategory.CARD -> listOf(
            FieldTemplate("bank_name", "Nama Bank / Penerbit", "BCA, Mandiri, BRI, BNI, Jago, Visa...", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("card_number", "Nomor Kartu (16 Digit)", "4532 1234 5678 9012", FieldType.NUMBER, SensitivityTier.MASKED, isAdvanced = false),
            FieldTemplate("cardholder", "Nama di Kartu", "NAMA PEMILIK KARTU", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("card_expiry", "Masa Berlaku (MM/YY)", "08/29", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("card_cvv", "CVV / CVC", "3–4 digit di belakang kartu", FieldType.CRITICAL_SECRET, SensitivityTier.CRITICAL, isAdvanced = false),
            // Advanced
            FieldTemplate("card_network", "Jaringan Kartu", "Visa / Mastercard / GPN / JCB", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("atm_pin", "PIN Kartu ATM", "6 digit PIN ATM", FieldType.CRITICAL_SECRET, SensitivityTier.CRITICAL, isAdvanced = true),
            FieldTemplate("notes", "Catatan Kartu", "Limit kartu, tanggal tagihan, dll.", FieldType.MULTILINE, SensitivityTier.STANDARD, isAdvanced = true)
        )

        CredentialCategory.BANK -> listOf(
            FieldTemplate("bank_name", "Nama Bank / E-Wallet", "BCA, BRI, Mandiri, BNI, BSI, Jago, SeaBank, DANA...", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("account_number", "Nomor Rekening / HP", "Nomor rekening bank", FieldType.NUMBER, SensitivityTier.MASKED, isAdvanced = false),
            FieldTemplate("ibanking_id", "User ID / Login M-Banking", "User ID atau email login", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("ibanking_pass", "Password / Kode Akses", "Kata sandi login M-Banking", FieldType.SECRET, SensitivityTier.MASKED, isAdvanced = false),
            // Advanced
            FieldTemplate("account_holder", "Nama Pemilik Rekening", "Sesuai buku tabungan", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("tx_pin", "PIN Transaksi / m-PIN", "6 digit PIN transaksi", FieldType.CRITICAL_SECRET, SensitivityTier.CRITICAL, isAdvanced = true),
            FieldTemplate("notes", "Catatan Rekening", "Cabang, kode SWIFT, dll.", FieldType.MULTILINE, SensitivityTier.STANDARD, isAdvanced = true)
        )

        CredentialCategory.IDENTITY -> listOf(
            FieldTemplate("doc_type", "Jenis Dokumen", "KTP / KK / Paspor / SIM / NPWP / BPJS", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("full_name", "Nama Lengkap", "Sesuai dokumen resmi", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("nik", "NIK / Nomor Dokumen Utama", "16 digit NIK atau nomor paspor/SIM", FieldType.NUMBER, SensitivityTier.MASKED, isAdvanced = false),
            // Advanced
            FieldTemplate("kk_number", "Nomor Kartu Keluarga (KK)", "16 digit nomor KK", FieldType.NUMBER, SensitivityTier.MASKED, isAdvanced = true),
            FieldTemplate("birth_info", "Tempat & Tanggal Lahir", "Jakarta, 01 Jan 1990", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("expiry_date", "Masa Berlaku", "DD/MM/YYYY atau Seumur Hidup", FieldType.DATE, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("address", "Alamat di Dokumen", "Alamat lengkap sesuai KTP/KK", FieldType.MULTILINE, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("notes", "Catatan Tambahan", "Instansi penerbit, nomor BPJS, dll.", FieldType.MULTILINE, SensitivityTier.STANDARD, isAdvanced = true)
        )

        CredentialCategory.CRYPTO -> listOf(
            FieldTemplate("network", "Jaringan / Wallet", "Bitcoin, Ethereum, Solana, Binance, Phantom...", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("wallet_address", "Public Wallet Address", "0x... / bc1... / base58", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("seed_phrase", "Seed / Recovery Phrase", "12 atau 24 kata rahasia wallet", FieldType.CRITICAL_SECRET, SensitivityTier.CRITICAL, isAdvanced = false),
            // Advanced
            FieldTemplate("private_key", "Private Key", "Kunci privat wallet", FieldType.CRITICAL_SECRET, SensitivityTier.CRITICAL, isAdvanced = true),
            FieldTemplate("passphrase", "Passphrase Tambahan (25th Word)", "Opsional jika digunakan", FieldType.CRITICAL_SECRET, SensitivityTier.CRITICAL, isAdvanced = true),
            FieldTemplate("notes", "Catatan Wallet", "Derivation path, hardware device, dll.", FieldType.MULTILINE, SensitivityTier.STANDARD, isAdvanced = true)
        )

        CredentialCategory.PERSONAL_INFO -> listOf(
            FieldTemplate("phone_primary", "Nomor Telepon", "+62 8xx-xxxx-xxxx", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("address", "Alamat Lengkap", "Jalan, RT/RW, Kota, Kode Pos", FieldType.MULTILINE, SensitivityTier.STANDARD, isAdvanced = false),
            // Advanced
            FieldTemplate("email", "Email Pribadi", "nama@email.com", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("emergency_contact", "Kontak Darurat", "Nama, hubungan & nomor telepon", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = true),
            FieldTemplate("medical_info", "Golongan Darah & Medis", "Gol. darah, alergi, riwayat penting", FieldType.MULTILINE, SensitivityTier.MASKED, isAdvanced = true),
            FieldTemplate("notes", "Informasi Lainnya", "Catatan keluarga lainnya", FieldType.MULTILINE, SensitivityTier.STANDARD, isAdvanced = true)
        )

        CredentialCategory.CUSTOM -> listOf(
            FieldTemplate("custom_1", "Informasi Utama", "Masukkan nilai...", FieldType.TEXT, SensitivityTier.STANDARD, isAdvanced = false),
            FieldTemplate("custom_2", "Kode / Data Rahasia", "Masukkan rahasia...", FieldType.SECRET, SensitivityTier.MASKED, isAdvanced = false)
        )
    }

    fun resolveCategory(raw: String): CredentialCategory = when (raw) {
        "FINANCIAL" -> CredentialCategory.BANK // backward compatibility with v1.0.0 records
        else -> runCatching { CredentialCategory.valueOf(raw) }.getOrDefault(CredentialCategory.CUSTOM)
    }

    fun maskValue(raw: String, tier: SensitivityTier, fieldKey: String = ""): String {
        if (raw.isEmpty()) return ""
        return when (tier) {
            SensitivityTier.STANDARD -> raw
            SensitivityTier.CRITICAL -> "••••••••••••"
            SensitivityTier.MASKED -> {
                val clean = raw.replace(" ", "")
                if ((fieldKey.contains("card") || fieldKey.contains("account") || fieldKey.contains("nik") || fieldKey.contains("kk")) && clean.length >= 8) {
                    "•••• •••• ${clean.takeLast(4)}"
                } else {
                    "••••••••••••"
                }
            }
        }
    }

    fun formatCardNumber(raw: String, masked: Boolean): String {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return "•••• •••• •••• ••••"
        return if (masked) {
            val last4 = digits.takeLast(4).padStart(4, '•')
            "••••  ••••  ••••  $last4"
        } else {
            digits.chunked(4).joinToString("  ")
        }
    }
}

data class DecryptedField(
    val id: String,
    val fieldKey: String,
    val fieldLabel: String,
    val fieldType: FieldType,
    val tier: SensitivityTier,
    val value: String,
    val maskedHint: String,
    val sortOrder: Int
)

@Serializable
data class BackupHeaderJson(
    val schemaVersion: Int = 1,
    val appVersionCode: Int = 110,
    val createdAtUtc: Long,
    val vaultUuid: String,
    val kdfMemoryKiB: Int,
    val kdfIterations: Int,
    val kdfParallelism: Int,
    val recoverySaltB64: String,
    val wrappedDekRecoveryB64: String,
    val backupHkdfNonceB64: String
)
