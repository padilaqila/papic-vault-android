<div align="center">

# PAPIC Vault

**Offline Personal & Family Digital Vault for Android**  
*Brankas Digital Pribadi & Keluarga — 100% Offline, Tanpa Izin Internet*

[![Download APK](https://img.shields.io/badge/Download-PAPIC--Vault%20v1.6.1-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/padilaqila/papic-vault-android/releases/latest/download/PAPIC-Vault-v1.6.1.apk)
[![Releases](https://img.shields.io/badge/Releases-GitHub-0F172A?style=for-the-badge&logo=github&logoColor=white)](https://github.com/padilaqila/papic-vault-android/releases)

![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Zero Internet](https://img.shields.io/badge/Internet%20Permission-NONE-10B981)
![Languages](https://img.shields.io/badge/Language-EN%20%7C%20ID-6366F1)

[English](#english) · [Bahasa Indonesia](#bahasa-indonesia)

</div>

---

<a name="english"></a>
## English

**PAPIC Vault** stores passwords, bank accounts, payment cards, identity documents, crypto keys, notes, and private files locally on your Android device. No accounts, no cloud sync, no ads, and **zero `INTERNET` permission** at the OS level.

### Core Security & Capabilities
- **Zero-Internet Architecture:** `INTERNET` and `ACCESS_NETWORK_STATE` are stripped from `AndroidManifest.xml`. Nothing leaves your device.
- **Layered Encryption:** SQLCipher AES-256 database, AES-256-GCM field encryption, Argon2id key derivation, Android Keystore, and Biometric unlock.
- **12-Word BIP39 Recovery:** Recover your vault offline or rotate your recovery key behind PIN verification.
- **Encrypted `.pvault` Backups:** Export locally or share to Google Drive, with full restore or safe merge.
- **Family Profiles:** Isolated vaults per family member on one device.
- **Bilingual & Offline Audit:** Supports English & Bahasa Indonesia, Dark & Light themes, and a local activity log.

### Install
1. Download **[PAPIC-Vault-v1.6.1.apk](https://github.com/padilaqila/papic-vault-android/releases/latest/download/PAPIC-Vault-v1.6.1.apk)**.
2. Open the APK and install it on Android 8.0+.
3. Set your 6-digit PIN and back up your **12-word recovery phrase** offline.

---

<a name="bahasa-indonesia"></a>
## Bahasa Indonesia

**PAPIC Vault** adalah brankas lokal untuk menyimpan sandi akun, rekening bank, kartu pembayaran, dokumen identitas, dompet kripto, catatan, dan berkas penting di Android. Tanpa akun, tanpa server, tanpa iklan, dan **tanpa izin `INTERNET`** di level sistem.

### Keamanan & Fitur Utama
- **Tanpa Izin Internet:** `INTERNET` dan `ACCESS_NETWORK_STATE` diblokir permanen di `AndroidManifest.xml`. Data tidak pernah dikirim ke mana pun.
- **Enkripsi Berlapis:** Database SQLCipher AES-256, enkripsi per-kolom AES-256-GCM, Argon2id, Android Keystore, dan Biometrik.
- **Kunci Pemulihan 12 Kata (BIP39):** Pulihkan brankas secara offline atau perbarui kunci pemulihan dengan verifikasi PIN.
- **Backup Terenkripsi `.pvault`:** Simpan di perangkat atau bagikan ke Google Drive, mendukung pulih penuh maupun gabung data.
- **Multi-Profil Keluarga:** Ruang brankas terpisah untuk setiap anggota keluarga.
- **Dwi-Bahasa & Log Lokal:** Tersedia dalam Bahasa Indonesia & English, tema Gelap & Terang, serta log aktivitas offline.

### Cara Pasang
1. Unduh **[PAPIC-Vault-v1.6.1.apk](https://github.com/padilaqila/papic-vault-android/releases/latest/download/PAPIC-Vault-v1.6.1.apk)**.
2. Buka file APK dan pasang di Android 8.0 ke atas.
3. Buat PIN 6-digit dan catat **12 kata pemulihan** di tempat aman.

---

## Build from Source
```bash
cd android
gradle testDebugUnitTest assembleRelease --no-daemon
```
*Requires JDK 17, Android SDK 35, and `sdk.dir` in `android/local.properties`.*

**Contact:** `padilaqila@gmail.com`
