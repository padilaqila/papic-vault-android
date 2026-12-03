package com.papic.vault.core.model

import kotlinx.serialization.Serializable

enum class CredentialCategory(val label: String, val shortLabel: String) {
    EMAIL("Akun Email", "Email"),
    SOCIAL_MEDIA("Media Sosial", "Sosmed"),
    LOGIN("Akun & Website Lain", "Akun"),
    CARD("Kartu Debit & Kredit", "Kartu"),
    BANK("Rekening Bank & E-Wallet", "Bank"),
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
    val isAdvanced: Boolean = false,
    val prompt: String = "",
    val helper: String = "",
    val isRequired: Boolean = false,
    val quickPicks: List<String> = emptyList()
)

object CredentialTemplates {
    val NOTE_CATEGORIES = listOf(
        "Umum", "Keluarga", "Kesehatan & Medis", "Properti & Aset", "Pekerjaan", "Darurat"
    )

    /**
     * Categories that derive their display title automatically from primary fields
     * (e.g., Bank Name, Email address, Social Media platform, Document type, Crypto network)
     * so users never feel like they are typing the same name twice.
     */
    fun usesAutoTitle(category: CredentialCategory): Boolean = when (category) {
        CredentialCategory.EMAIL,
        CredentialCategory.SOCIAL_MEDIA,
        CredentialCategory.BANK,
        CredentialCategory.CARD,
        CredentialCategory.IDENTITY,
        CredentialCategory.CRYPTO -> true
        CredentialCategory.LOGIN,
        CredentialCategory.PERSONAL_INFO,
        CredentialCategory.CUSTOM -> false
    }

    /**
     * Derives a clean, human-friendly title from the entered field values.
     */
    fun deriveSmartTitle(category: CredentialCategory, fieldValues: Map<String, String>): String {
        fun v(key: String) = fieldValues[key]?.trim().orEmpty()
        return when (category) {
            CredentialCategory.EMAIL -> {
                val email = v("email")
                if (email.contains("@")) {
                    val user = email.substringBefore("@")
                    val domain = email.substringAfter("@").substringBefore(".")
                    val provider = when (domain.lowercase()) {
                        "gmail", "googlemail" -> "Gmail"
                        "yahoo", "ymail" -> "Yahoo"
                        "outlook", "hotmail", "live" -> "Outlook"
                        "icloud", "me" -> "iCloud"
                        "proton", "protonmail" -> "Proton"
                        else -> domain.replaceFirstChar { it.uppercase() }
                    }
                    if (provider.isNotBlank() && user.isNotBlank()) "$provider · $user" else email
                } else email
            }
            CredentialCategory.SOCIAL_MEDIA -> {
                val platform = v("platform")
                val username = v("username")
                when {
                    platform.isNotBlank() && username.isNotBlank() -> {
                        val handle = if (username.startsWith("@")) username else "@$username"
                        "$platform · $handle"
                    }
                    platform.isNotBlank() -> platform
                    username.isNotBlank() -> username
                    else -> v("email").ifBlank { v("phone") }
                }
            }
            CredentialCategory.BANK -> {
                val bank = v("bank_name")
                val acc = v("account_number").filter { it.isDigit() }
                when {
                    bank.isNotBlank() && acc.length >= 4 -> "$bank · ${acc.takeLast(4)}"
                    bank.isNotBlank() -> bank
                    else -> v("ibanking_id")
                }
            }
            CredentialCategory.CARD -> {
                val bank = v("bank_name")
                val num = v("card_number").filter { it.isDigit() }
                when {
                    bank.isNotBlank() && num.length >= 4 -> "$bank · ${num.takeLast(4)}"
                    bank.isNotBlank() -> bank
                    num.length >= 4 -> "Kartu · ${num.takeLast(4)}"
                    else -> ""
                }
            }
            CredentialCategory.IDENTITY -> {
                val doc = v("doc_type")
                val name = v("full_name")
                when {
                    doc.isNotBlank() && name.isNotBlank() -> "$doc · $name"
                    doc.isNotBlank() -> doc
                    else -> name
                }
            }
            CredentialCategory.CRYPTO -> v("network").ifBlank { v("wallet_address").take(14) }
            else -> ""
        }
    }

    fun fieldsFor(category: CredentialCategory): List<FieldTemplate> = when (category) {
        CredentialCategory.EMAIL -> listOf(
            FieldTemplate(
                key = "email",
                label = "Alamat Email",
                placeholder = "nama@gmail.com",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Apa alamat email yang ingin disimpan?",
                helper = "Tekan chip domain di bawah untuk melengkapi lebih cepat.",
                isRequired = true
            ),
            FieldTemplate(
                key = "password",
                label = "Kata Sandi Email",
                placeholder = "Masukkan atau acak sandi",
                fieldType = FieldType.SECRET,
                tier = SensitivityTier.MASKED,
                isAdvanced = false,
                prompt = "Masukkan kata sandi email ini",
                helper = "Disimpan terenkripsi AES-256-GCM di perangkat Anda.",
                isRequired = false
            ),
            FieldTemplate(
                key = "recovery_email",
                label = "Email Pemulihan",
                placeholder = "cadangan@email.com",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Ada email pemulihan (recovery)?",
                helper = "Opsional — bisa dilewati jika tidak menggunakan email cadangan.",
                isRequired = false
            ),
            FieldTemplate(
                key = "phone",
                label = "Nomor HP Terhubung",
                placeholder = "+62 8xx-xxxx-xxxx",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Nomor HP yang terhubung ke email?",
                helper = "Untuk verifikasi OTP atau pemulihan akun."
            ),
            FieldTemplate(
                key = "two_fa",
                label = "Kunci 2FA / Authenticator",
                placeholder = "Secret key atau metode 2FA",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "Kunci 2FA atau metode verifikasi?",
                helper = "Simpan secret key authenticator atau catatan 2FA."
            ),
            FieldTemplate(
                key = "recovery_info",
                label = "Kode Pemulihan (Backup Codes)",
                placeholder = "Tempel kode cadangan di sini",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "Kode pemulihan (Backup Codes)?",
                helper = "Kode sekali pakai jika kehilangan akses perangkat."
            ),
            FieldTemplate(
                key = "notes",
                label = "Catatan Tambahan",
                placeholder = "Pertanyaan keamanan atau catatan lain",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada catatan tambahan?"
            )
        )

        CredentialCategory.SOCIAL_MEDIA -> listOf(
            FieldTemplate(
                key = "platform",
                label = "Platform Media Sosial",
                placeholder = "Instagram, TikTok, X, WhatsApp...",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Media sosial apa yang ingin disimpan?",
                helper = "Pilih cepat di bawah atau ketik nama aplikasinya.",
                isRequired = true,
                quickPicks = listOf("Instagram", "TikTok", "WhatsApp", "X", "Facebook", "Telegram", "YouTube", "Discord", "Threads", "LinkedIn")
            ),
            FieldTemplate(
                key = "username",
                label = "Username / Handle",
                placeholder = "@username",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Apa username akun ini?",
                helper = "Opsional jika akun hanya login menggunakan email atau nomor HP.",
                isRequired = false
            ),
            FieldTemplate(
                key = "password",
                label = "Kata Sandi",
                placeholder = "Masukkan atau acak sandi",
                fieldType = FieldType.SECRET,
                tier = SensitivityTier.MASKED,
                isAdvanced = false,
                prompt = "Masukkan kata sandi akun",
                helper = "Gunakan tombol Acak Sandi jika ingin membuat sandi baru yang kuat.",
                isRequired = false
            ),
            FieldTemplate(
                key = "email",
                label = "Email Terdaftar",
                placeholder = "nama@gmail.com",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Email yang terhubung ke akun ini?",
                helper = "Opsional — lewati jika login pakai nomor telepon atau username saja.",
                isRequired = false
            ),
            FieldTemplate(
                key = "phone",
                label = "Nomor Telepon Terdaftar",
                placeholder = "+62 8xx-xxxx-xxxx",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Nomor telepon yang terhubung?",
                helper = "Opsional — berguna untuk OTP atau pemulihan akun.",
                isRequired = false
            ),
            FieldTemplate(
                key = "two_fa",
                label = "Kunci 2FA / Authenticator",
                placeholder = "Secret key atau metode 2FA",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "Kunci 2FA / Authenticator?"
            ),
            FieldTemplate(
                key = "recovery_info",
                label = "Kode Pemulihan (Backup Codes)",
                placeholder = "Backup codes media sosial",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "Kode pemulihan (Backup Codes)?"
            ),
            FieldTemplate(
                key = "notes",
                label = "Catatan Tambahan",
                placeholder = "PIN akun, pertanyaan keamanan, dll.",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada catatan tambahan?"
            )
        )

        CredentialCategory.LOGIN -> listOf(
            FieldTemplate(
                key = "email",
                label = "Email / Username",
                placeholder = "nama@gmail.com atau username",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Email atau username untuk login?",
                helper = "Masukkan identitas login utama untuk akun ini."
            ),
            FieldTemplate(
                key = "password",
                label = "Kata Sandi",
                placeholder = "Masukkan atau acak sandi",
                fieldType = FieldType.SECRET,
                tier = SensitivityTier.MASKED,
                isAdvanced = false,
                prompt = "Masukkan kata sandi akun",
                helper = "Terenkripsi lokal di brankas Anda."
            ),
            FieldTemplate(
                key = "username",
                label = "Username Alternatif / ID",
                placeholder = "Opsional bila berbeda dari email",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada username atau User ID alternatif?"
            ),
            FieldTemplate(
                key = "website",
                label = "Website / Aplikasi",
                placeholder = "https://...",
                fieldType = FieldType.URL,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Alamat website atau URL login?"
            ),
            FieldTemplate(
                key = "two_fa",
                label = "Kunci 2FA / Authenticator",
                placeholder = "Secret key atau metode 2FA",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "Kunci 2FA / Authenticator?"
            ),
            FieldTemplate(
                key = "recovery_info",
                label = "Kode Pemulihan (Recovery Codes)",
                placeholder = "Backup codes atau email cadangan",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "Kode pemulihan (Recovery Codes)?"
            ),
            FieldTemplate(
                key = "notes",
                label = "Catatan Tambahan",
                placeholder = "Pertanyaan keamanan atau catatan lain",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada catatan tambahan?"
            )
        )

        CredentialCategory.CARD -> listOf(
            FieldTemplate(
                key = "bank_name",
                label = "Nama Bank / Penerbit",
                placeholder = "BCA, Mandiri, BRI, BNI, Jago...",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Kartu ini dari bank atau penerbit apa?",
                helper = "Nama kartu akan otomatis dibuat dari sini — tidak perlu ketik dua kali.",
                isRequired = true,
                quickPicks = listOf("BCA", "Mandiri", "BRI", "BNI", "BSI", "Jago", "SeaBank", "CIMB Niaga", "blu")
            ),
            FieldTemplate(
                key = "card_number",
                label = "Nomor Kartu (16 Digit)",
                placeholder = "4532 1234 5678 9012",
                fieldType = FieldType.NUMBER,
                tier = SensitivityTier.MASKED,
                isAdvanced = false,
                prompt = "Masukkan 16 digit nomor kartu",
                helper = "Otomatis diformat setiap 4 angka dan tampil di kartu 3D."
            ),
            FieldTemplate(
                key = "cardholder",
                label = "Nama di Kartu",
                placeholder = "NAMA PEMILIK KARTU",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Siapa nama yang tertera di kartu?"
            ),
            FieldTemplate(
                key = "card_expiry",
                label = "Masa Berlaku (MM/YY)",
                placeholder = "08/29",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Kapan masa berlaku kartu (MM/YY)?"
            ),
            FieldTemplate(
                key = "card_cvv",
                label = "CVV / CVC",
                placeholder = "3–4 digit di belakang kartu",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = false,
                prompt = "Berapa kode CVV / CVC kartu?",
                helper = "3–4 digit keamanan di bagian belakang kartu."
            ),
            FieldTemplate(
                key = "card_network",
                label = "Jaringan Kartu",
                placeholder = "Visa / Mastercard / GPN / JCB",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Apa jaringan kartu ini?",
                quickPicks = listOf("Visa", "Mastercard", "GPN", "JCB", "Amex")
            ),
            FieldTemplate(
                key = "atm_pin",
                label = "PIN Kartu ATM",
                placeholder = "6 digit PIN ATM",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "PIN Kartu ATM (opsional)?"
            ),
            FieldTemplate(
                key = "notes",
                label = "Catatan Kartu",
                placeholder = "Limit kartu, tanggal tagihan, dll.",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada catatan untuk kartu ini?"
            )
        )

        CredentialCategory.BANK -> listOf(
            FieldTemplate(
                key = "bank_name",
                label = "Nama Bank / E-Wallet",
                placeholder = "BCA, BRI, Mandiri, BNI, Jago, DANA...",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Rekening bank atau e-wallet apa?",
                helper = "Otomatis jadi judul rekening — nanti bisa ditambah label seperti \"Gaji\" di akhir.",
                isRequired = true,
                quickPicks = listOf("BCA", "Mandiri", "BRI", "BNI", "BSI", "Jago", "SeaBank", "DANA", "GoPay", "OVO", "blu", "CIMB")
            ),
            FieldTemplate(
                key = "account_number",
                label = "Nomor Rekening / HP",
                placeholder = "Nomor rekening atau nomor HP e-wallet",
                fieldType = FieldType.NUMBER,
                tier = SensitivityTier.MASKED,
                isAdvanced = false,
                prompt = "Berapa nomor rekening / nomor HP-nya?",
                helper = "Disembunyikan sebagian saat tidak dibuka."
            ),
            FieldTemplate(
                key = "ibanking_id",
                label = "User ID / Login M-Banking",
                placeholder = "User ID atau email login",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "User ID untuk login M-Banking?",
                helper = "Opsional — lewati jika hanya ingin menyimpan nomor rekening."
            ),
            FieldTemplate(
                key = "ibanking_pass",
                label = "Password / Kode Akses",
                placeholder = "Kata sandi login M-Banking",
                fieldType = FieldType.SECRET,
                tier = SensitivityTier.MASKED,
                isAdvanced = false,
                prompt = "Password atau Kode Akses M-Banking?",
                helper = "Opsional — terenkripsi dengan tingkat keamanan tinggi."
            ),
            FieldTemplate(
                key = "account_holder",
                label = "Nama Pemilik Rekening",
                placeholder = "Sesuai buku tabungan",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Nama pemilik rekening?"
            ),
            FieldTemplate(
                key = "tx_pin",
                label = "PIN Transaksi / m-PIN",
                placeholder = "6 digit PIN transaksi",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "PIN Transaksi / m-PIN?"
            ),
            FieldTemplate(
                key = "notes",
                label = "Catatan Rekening",
                placeholder = "Cabang, kode SWIFT, dll.",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada catatan tambahan rekening?"
            )
        )

        CredentialCategory.IDENTITY -> listOf(
            FieldTemplate(
                key = "doc_type",
                label = "Jenis Dokumen",
                placeholder = "KTP / KK / Paspor / SIM / NPWP / BPJS",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Dokumen identitas apa yang disimpan?",
                helper = "Pilih cepat di bawah atau ketik jenis dokumennya.",
                isRequired = true,
                quickPicks = listOf("KTP", "Kartu Keluarga", "Paspor", "SIM A", "SIM C", "NPWP", "BPJS")
            ),
            FieldTemplate(
                key = "full_name",
                label = "Nama Lengkap",
                placeholder = "Sesuai dokumen resmi",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Siapa nama lengkap di dokumen?"
            ),
            FieldTemplate(
                key = "nik",
                label = "NIK / Nomor Dokumen Utama",
                placeholder = "16 digit NIK atau nomor paspor/SIM",
                fieldType = FieldType.NUMBER,
                tier = SensitivityTier.MASKED,
                isAdvanced = false,
                prompt = "Masukkan nomor dokumen / NIK"
            ),
            FieldTemplate(
                key = "kk_number",
                label = "Nomor Kartu Keluarga (KK)",
                placeholder = "16 digit nomor KK",
                fieldType = FieldType.NUMBER,
                tier = SensitivityTier.MASKED,
                isAdvanced = true,
                prompt = "Nomor Kartu Keluarga (16 digit)?"
            ),
            FieldTemplate(
                key = "birth_info",
                label = "Tempat & Tanggal Lahir",
                placeholder = "Jakarta, 01 Jan 1990",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Tempat & tanggal lahir?"
            ),
            FieldTemplate(
                key = "expiry_date",
                label = "Masa Berlaku",
                placeholder = "DD/MM/YYYY atau Seumur Hidup",
                fieldType = FieldType.DATE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Masa berlaku dokumen?"
            ),
            FieldTemplate(
                key = "address",
                label = "Alamat di Dokumen",
                placeholder = "Alamat lengkap sesuai KTP/KK",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Alamat sesuai dokumen?"
            ),
            FieldTemplate(
                key = "notes",
                label = "Catatan Tambahan",
                placeholder = "Instansi penerbit, nomor BPJS, dll.",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada catatan tambahan?"
            )
        )

        CredentialCategory.CRYPTO -> listOf(
            FieldTemplate(
                key = "network",
                label = "Jaringan / Wallet",
                placeholder = "Bitcoin, Ethereum, Solana, Phantom...",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Jaringan atau wallet kripto apa?",
                helper = "Otomatis menjadi judul wallet Anda.",
                isRequired = true,
                quickPicks = listOf("Bitcoin", "Ethereum", "Solana", "Phantom", "Binance", "Polygon", "Tron", "Base", "Arbitrum")
            ),
            FieldTemplate(
                key = "wallet_address",
                label = "Public Wallet Address",
                placeholder = "0x... / bc1... / base58",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Alamat publik (Wallet Address)?"
            ),
            FieldTemplate(
                key = "seed_phrase",
                label = "Seed / Recovery Phrase",
                placeholder = "12 atau 24 kata rahasia wallet",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = false,
                prompt = "Masukkan Seed / Recovery Phrase",
                helper = "Disimpan terenkripsi offline — tidak pernah meninggalkan perangkat."
            ),
            FieldTemplate(
                key = "private_key",
                label = "Private Key",
                placeholder = "Kunci privat wallet",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "Private Key wallet (opsional)?"
            ),
            FieldTemplate(
                key = "passphrase",
                label = "Passphrase Tambahan (25th Word)",
                placeholder = "Opsional jika digunakan",
                fieldType = FieldType.CRITICAL_SECRET,
                tier = SensitivityTier.CRITICAL,
                isAdvanced = true,
                prompt = "Passphrase tambahan (kata ke-25)?"
            ),
            FieldTemplate(
                key = "notes",
                label = "Catatan Wallet",
                placeholder = "Derivation path, hardware device, dll.",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada catatan tambahan untuk wallet?"
            )
        )

        CredentialCategory.PERSONAL_INFO -> listOf(
            FieldTemplate(
                key = "phone_primary",
                label = "Nomor Telepon",
                placeholder = "+62 8xx-xxxx-xxxx",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Berapa nomor telepon utamanya?"
            ),
            FieldTemplate(
                key = "address",
                label = "Alamat Lengkap",
                placeholder = "Jalan, RT/RW, Kota, Kode Pos",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Di mana alamat lengkapnya?"
            ),
            FieldTemplate(
                key = "email",
                label = "Email Pribadi",
                placeholder = "nama@email.com",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Email pribadi (opsional)?"
            ),
            FieldTemplate(
                key = "emergency_contact",
                label = "Kontak Darurat",
                placeholder = "Nama, hubungan & nomor telepon",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Siapa kontak daruratnya?"
            ),
            FieldTemplate(
                key = "medical_info",
                label = "Golongan Darah & Medis",
                placeholder = "Gol. darah, alergi, riwayat penting",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.MASKED,
                isAdvanced = true,
                prompt = "Info golongan darah atau medis?"
            ),
            FieldTemplate(
                key = "notes",
                label = "Informasi Lainnya",
                placeholder = "Catatan keluarga lainnya",
                fieldType = FieldType.MULTILINE,
                tier = SensitivityTier.STANDARD,
                isAdvanced = true,
                prompt = "Ada catatan tambahan?"
            )
        )

        CredentialCategory.CUSTOM -> listOf(
            FieldTemplate(
                key = "custom_1",
                label = "Informasi Utama",
                placeholder = "Masukkan nilai...",
                fieldType = FieldType.TEXT,
                tier = SensitivityTier.STANDARD,
                isAdvanced = false,
                prompt = "Masukkan informasi utama"
            ),
            FieldTemplate(
                key = "custom_2",
                label = "Kode / Data Rahasia",
                placeholder = "Masukkan rahasia...",
                fieldType = FieldType.SECRET,
                tier = SensitivityTier.MASKED,
                isAdvanced = false,
                prompt = "Ada kode atau data rahasia?",
                helper = "Opsional — bisa dilewati atau tambah field kustom di halaman akhir."
            )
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
