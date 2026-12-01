# PAPIC Vault

**Private, 100% Offline Personal & Family Digital Vault for Android (Kotlin + Jetpack Compose).**  
*Brankas Digital Pribadi & Keluarga 100% Offline untuk Android — Tanpa Izin Internet.*

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)](https://github.com/padilaqila/papic-vault-android/releases/latest)
[![Internet Permission](https://img.shields.io/badge/Internet%20Permission-NONE-0F172A)](#security-architecture)
[![Language](https://img.shields.io/badge/Languages-English%20%7C%20Bahasa%20Indonesia-2563EB)](#features)

---

## Download APK / Unduh APK
- **Direct Download (1-Click):** **[PAPIC-Vault-v1.5.0.apk](https://github.com/padilaqila/papic-vault-android/releases/latest/download/PAPIC-Vault-v1.5.0.apk)** (`minSdk 26` · `targetSdk 35` · `arm64-v8a` & `armeabi-v7a`)
- **All Releases:** [GitHub Releases](https://github.com/padilaqila/papic-vault-android/releases)

---

## English

### Why PAPIC Vault?
PAPIC Vault stores passwords, debit/credit cards, bank accounts, identity documents, crypto wallets, encrypted attachments, and personal notes strictly on your Android device — with **zero `INTERNET` permission** at the OS level.

### Key Features
- **Zero-Network Guarantee:** `android.permission.INTERNET` and `ACCESS_NETWORK_STATE` are explicitly stripped in `AndroidManifest.xml`.
- **Layered Encryption:** SQLCipher AES-256 local database + AES-256-GCM per-field encryption + Argon2id KDF + Android Keystore + Biometric unlock.
- **12-Word BIP39 Recovery Phrase:** Offline key recovery and PIN-verified phrase rotation.
- **Encrypted `.pvault` Backups:** Export locally or share directly to Google Drive, with full restore or safe merge.
- **Family Multi-Profiles:** Keep personal and family members' vaults cleanly separated with a compact horizontal switcher.
- **Modern UX:** Seamless Home dashboard, portrait card silhouette with 1-tap copy (Card Number & CVC), auto-spaced 16-digit Card/ID input, Google Keep-style notes, Dark & Light themes, and instant **English / Bahasa Indonesia** switching.
- **Offline Activity Log:** Tracks logins, item views, copies, backups, and screenshot detections locally.

---

## Bahasa Indonesia

### Tentang PAPIC Vault
PAPIC Vault adalah brankas digital pribadi dan keluarga untuk menyimpan akun, kartu debit/kredit, rekening bank, identitas (KTP/KK/Paspor), dompet kripto, catatan, serta lampiran foto/PDF secara **100% offline** di perangkat Anda tanpa izin internet sama sekali.

### Fitur Utama
- **Tanpa Izin Internet:** `INTERNET` & `ACCESS_NETWORK_STATE` diblokir permanen di `AndroidManifest.xml`.
- **Enkripsi Berlapis:** Database lokal SQLCipher AES-256 + enkripsi per-field AES-256-GCM + Argon2id + Android Keystore + Biometrik.
- **Kunci Pemulihan 12 Kata (BIP39):** Pemulihan offline dan rotasi kunci yang dilindungi verifikasi PIN.
- **Cadangan Terenkripsi (`.pvault`):** Simpan lokal atau bagikan langsung ke Google Drive, mendukung pemulihan penuh maupun gabung (*merge*).
- **Multi-Profil Keluarga & Dwi-Bahasa:** Pisahkan ruang brankas per anggota keluarga, lengkap dengan pilihan bahasa **Indonesia & English**, tema **Gelap & Terang**, serta **Log Aktivitas** offline.

---

## Build from Source
1. Install **JDK 17** and **Android SDK 35**, then configure `android/local.properties` (`sdk.dir=<path-to-sdk>`).
2. Run unit tests & build the release APK:
   ```bash
   cd android
   gradle testDebugUnitTest assembleRelease --no-daemon
   ```
3. Output APK: `android/app/build/outputs/apk/release/PAPIC-Vault-v1.5.0.apk`.

## Contact
- Developer: `padilaqila@gmail.com`
