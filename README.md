# PAPIC Vault (Android)

**PAPIC Vault** adalah brankas digital pribadi & keluarga berbasis **Native Android (Kotlin + Jetpack Compose)** yang bekerja **100% offline** tanpa izin `INTERNET` sama sekali.

## Fitur Utama
- **Zero-Internet Architecture:** Izin `android.permission.INTERNET` dan `ACCESS_NETWORK_STATE` diblokir permanen di `AndroidManifest.xml`.
- **Enkripsi Berlapis:** Database lokal SQLCipher AES-256 + enkripsi per-field AES-256-GCM + Argon2id KDF + Android Keystore + Biometrik (`BiometricPrompt`).
- **Kunci Pemulihan 12 Kata (BIP39):** Pemulihan offline dan rotasi kunci yang dilindungi verifikasi PIN.
- **Cadangan Terenkripsi (`.pvault`):** Ekspor ke perangkat atau bagikan langsung ke Google Drive, serta pemulihan penuh/gabung (*merge*).
- **Multi-Profil Keluarga:** Isolasi data per anggota keluarga dengan slider profil horizontal yang ringkas.
- **Kategori Lengkap:** Akun & Login, Kartu (siluet portrait dengan 1-tap salin Nomor & CVC), Rekening Bank populer Indonesia, Identitas (auto-spasi & validasi 16 digit NIK/KK), Dompet Kripto, Catatan ala Google Keep, serta Lampiran foto/PDF terenkripsi.
- **Log Aktivitas Offline:** Mencatat riwayat login, akses data, salin, backup, dan deteksi screenshot secara lokal.
- **Tema Gelap & Terang:** Mendukung mode gelap dan terang adaptif untuk layar HP kecil hingga tablet.

## Unduh APK Rilis
- [PAPIC-Vault-v1.4.1.apk](releases/PAPIC-Vault-v1.4.1.apk) (`minSdk 26`, `targetSdk 35`, `arm64-v8a` & `armeabi-v7a`)

## Struktur Proyek
```text
├── android/          # Aplikasi Native Android (Kotlin + Jetpack Compose + Room/SQLCipher)
├── docs/             # PRD.md & design.md
└── releases/         # Build APK rilis siap pasang
```

## Build dari Source
1. Pastikan **JDK 17** dan **Android SDK 35** terpasang, lalu buat `android/local.properties` berisi `sdk.dir=<path-to-android-sdk>`.
2. Jalankan unit test dan build APK rilis:
   ```bash
   cd android
   gradle testDebugUnitTest assembleRelease --no-daemon
   ```
3. Output APK berada di `android/app/build/outputs/apk/release/PAPIC-Vault-v<version>.apk`.

## Kontak
- Developer: `padilaqila@gmail.com`
