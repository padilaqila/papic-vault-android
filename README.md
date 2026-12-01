<div align="center">

# PAPIC Vault

**Your Private, 100% Offline Digital Vault for Android**  
*Brankas Digital Pribadi & Keluarga — 100% Offline Tanpa Izin Internet*

[![Download APK](https://img.shields.io/badge/Download-PAPIC--Vault%20v1.5.0-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/padilaqila/papic-vault-android/releases/latest/download/PAPIC-Vault-v1.5.0.apk)
[![Releases](https://img.shields.io/badge/All%20Releases-GitHub-0F172A?style=for-the-badge&logo=github&logoColor=white)](https://github.com/padilaqila/papic-vault-android/releases)

![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)
![Zero Internet](https://img.shields.io/badge/Internet%20Permission-NONE-10B981)
![Languages](https://img.shields.io/badge/Language-English%20%7C%20Indonesia-6366F1)

**Choose your language:** [English](#english) · [Bahasa Indonesia](#bahasa-indonesia)

</div>

---

<a name="english"></a>
## English

### Keep Your Sensitive Data Out of Notes & Chat Apps
Most people still save bank PINs, card CVVs, family ID numbers, or account passwords inside regular notes or messaging apps. **PAPIC Vault** gives you and your family a dedicated, encrypted digital safe that stays **completely offline** on your phone — no cloud accounts, no trackers, no ads, and **zero `INTERNET` permission**.

### What You Can Store Safely
| Category | Highlights |
| :--- | :--- |
| **Accounts & Logins** | Email, social media & app logins with 2FA keys, recovery codes, and built-in password generator |
| **Debit & Credit Cards** | Clean portrait card view with **1-tap copy** for Card Number & CVC, plus auto-spaced 16-digit validation |
| **Bank Accounts** | Indonesian & major banks with M-Banking credentials, account numbers, and transaction PINs |
| **Identity Documents** | National ID (NIK), Family Card (KK), Passport, and Driver's License with 16-digit formatting |
| **Crypto Wallets** | Public addresses, network icons, seed phrases, and private keys |
| **Personal Notes** | Simple, fast Google Keep-style notes for private memos |
| **Encrypted Files** | Store photos & PDFs (up to 15 MB per file) encrypted directly inside your local vault |

### Designed for Real People & Families
- **Zero-Internet Guarantee:** `INTERNET` and `ACCESS_NETWORK_STATE` permissions are permanently stripped from `AndroidManifest.xml`.
- **Military-Grade Local Encryption:** SQLCipher AES-256 database + AES-256-GCM per-field encryption + Argon2id KDF + Android Keystore + Fingerprint / Face unlock.
- **Family Multi-Profiles:** Create separate spaces for yourself, partner, parents, or kids — switchable with a compact horizontal slider.
- **12-Word BIP39 Recovery & `.pvault` Backup:** Recover access anytime with your 12-word phrase, export encrypted backups locally, or share directly to Google Drive.
- **English & Bahasa Indonesia:** Switch languages anytime from the welcome screen or Settings, with Dark & Light themes included.
- **Offline Activity Log:** Locally records unlocks, item views, copies, backups, and screenshot detections.

### Quick Install (Android)
1. Tap **[Download PAPIC-Vault-v1.5.0.apk](https://github.com/padilaqila/papic-vault-android/releases/latest/download/PAPIC-Vault-v1.5.0.apk)** on your Android phone.
2. Open the downloaded `.apk` file (allow *"Install from this source"* if prompted).
3. Create your 6-digit PIN, write down your **12-word recovery phrase** on paper, and you're ready!

---

<a name="bahasa-indonesia"></a>
## Bahasa Indonesia

### Berhenti Menyimpan Password & Data Penting di Catatan Biasa atau Chat
Banyak orang masih menyimpan PIN ATM, CVV kartu, foto KTP/KK, atau sandi akun di catatan bawaan HP maupun chat pribadi. **PAPIC Vault** hadir sebagai brankas digital khusus pribadi dan keluarga yang bekerja **100% offline** — tanpa akun cloud, tanpa iklan, tanpa pelacakan, dan **tidak memiliki izin `INTERNET` sama sekali**.

### Apa Saja yang Bisa Disimpan?
| Kategori | Keunggulan |
| :--- | :--- |
| **Akun & Login** | Gmail, media sosial, dan aplikasi lengkap dengan kunci 2FA, kode pemulihan & pembuat sandi acak |
| **Kartu Debit / Kredit** | Tampilan kartu portrait minimalis dengan **ketuk 1× untuk salin Nomor Kartu & CVC**, otomatis spasi 16 digit |
| **Rekening Bank** | Bank populer Indonesia lengkap dengan nomor rekening, user M-Banking, dan PIN transaksi |
| **Identitas (KTP / KK / SIM)** | Format & validasi otomatis 16 digit NIK/KK agar bebas salah ketik |
| **Dompet Kripto** | Alamat wallet, ikon jaringan asli, seed phrase & private key |
| **Catatan Pribadi** | Catatan cepat & simpel ala Google Keep yang tersimpan terenkripsi |
| **Lampiran Foto & PDF** | Simpan scan KTP, kartu keluarga, atau dokumen penting hingga 15 MB per file secara terenkripsi |

### Kenapa Memilih PAPIC Vault?
- **100% Offline Tanpa Izin Internet:** Izin `INTERNET` & `ACCESS_NETWORK_STATE` diblokir permanen di level sistem Android.
- **Keamanan Berlapis:** Database terenkripsi SQLCipher AES-256, enkripsi per-kolom AES-256-GCM, Argon2id, Android Keystore, dan buka kunci Biometrik.
- **Multi-Profil Keluarga:** Pisahkan data milik Anda, pasangan, orang tua, atau anak dengan slider profil yang ringkas.
- **Kunci Pemulihan 12 Kata & Backup `.pvault`:** Cadangkan data ke penyimpanan HP atau bagikan langsung ke Google Drive dalam bentuk file terenkripsi.
- **Dwi-Bahasa & Tema Gelap/Terang:** Ganti bahasa **Indonesia / English** serta tema **Gelap / Terang** kapan saja sesuai kenyamanan.
- **Log Aktivitas Offline:** Mencatat riwayat login, akses data, penyalinan, backup, hingga deteksi screenshot secara lokal.

### Cara Pasang di HP Android
1. Unduh **[PAPIC-Vault-v1.5.0.apk](https://github.com/padilaqila/papic-vault-android/releases/latest/download/PAPIC-Vault-v1.5.0.apk)** langsung dari HP Anda.
2. Buka file `.apk` tersebut lalu ketuk **Install** *(izinkan pemasangan dari browser/file manager jika diminta)*.
3. Buat PIN 6-digit, catat **12 kata pemulihan** di kertas yang aman, dan brankas siap digunakan.

---

## For Developers / Build from Source

```text
├── android/    # Native Android app (Kotlin + Jetpack Compose + Room/SQLCipher)
├── docs/       # Product requirements (PRD.md) & UI/UX specs (design.md)
└── releases/   # Pre-built release APKs
```

1. Ensure **JDK 17** and **Android SDK 35** are installed, and set `sdk.dir=<path-to-android-sdk>` in `android/local.properties`.
2. Run unit tests and build the release APK:
   ```bash
   cd android
   gradle testDebugUnitTest assembleRelease --no-daemon
   ```
3. Release output: `android/app/build/outputs/apk/release/PAPIC-Vault-v1.5.0.apk`

---

## Support & Feedback
Have suggestions, bug reports, or questions? Reach out at **padilaqila@gmail.com** or open a GitHub Issue.
