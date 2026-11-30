# Product Requirements Document (PRD) — PAPIC Vault

> **Produk:** PAPIC Vault — Personal & Family Offline Digital Vault  
> **Versi Dokumen:** 1.0.0 (Master Blueprint — Phase 1 Planning)  
> **Status:** Draft Menunggu Persetujuan Pemilik Produk (*Approval Gate*)  
> **Platform Target:** Native Android (`minSdk 26` / Android 8.0 → `targetSdk 35` / Android 15)  
> **Arsitektur:** 100% Offline-First · Local-Only · Zero Cloud · Zero Internet Permission  
> **Referensi Desain Utama (SSOT):** `docs/design.md` (v1.0.0) & `docs/Referensi UI.png`  
> **Bahasa Antarmuka Utama:** Bahasa Indonesia  

---

## Daftar Isi

1. [Product Overview](#1-product-overview)
2. [Product Vision](#2-product-vision)
3. [Product Goals](#3-product-goals)
4. [Target Users](#4-target-users)
5. [Product Principles](#5-product-principles)
6. [Existing Project Audit](#6-existing-project-audit)
7. [Product Scope](#7-product-scope)
8. [Out of Scope](#8-out-of-scope)
9. [User Personas](#9-user-personas)
10. [User Stories](#10-user-stories)
11. [Functional Requirements](#11-functional-requirements)
12. [Family Profile System](#12-family-profile-system)
13. [Personal Notes](#13-personal-notes)
14. [Credential Management](#14-credential-management)
15. [Authentication & Security](#15-authentication--security)
16. [Recovery Phrase System](#16-recovery-phrase-system)
17. [Offline Architecture](#17-offline-architecture)
18. [Local Data Storage](#18-local-data-storage)
19. [Encryption Architecture](#19-encryption-architecture)
20. [Backup & Restore](#20-backup--restore)
21. [Privacy Disclaimer & Onboarding](#21-privacy-disclaimer--onboarding)
22. [Home & Navigation](#22-home--navigation)
23. [UI/UX Requirements](#23-uiux-requirements)
24. [Design System Integration](#24-design-system-integration)
25. [Data Model](#25-data-model)
26. [User Flow](#26-user-flow)
27. [Error Handling](#27-error-handling)
28. [Security Threat Model](#28-security-threat-model)
29. [Non-Functional Requirements](#29-non-functional-requirements)
30. [Accessibility](#30-accessibility)
31. [Performance Requirements](#31-performance-requirements)
32. [Testing Requirements](#32-testing-requirements)
33. [Acceptance Criteria](#33-acceptance-criteria)
34. [Implementation Phases](#34-implementation-phases)
35. [Technical Risks](#35-technical-risks)
36. [Open Questions & Decisions](#36-open-questions--decisions)

---

## 1. Product Overview

**PAPIC Vault** adalah aplikasi brankas digital pribadi dan keluarga berbasis **Native Android** yang dirancang untuk menyimpan catatan penting, dokumen identitas, data finansial, akun login, aset kripto, serta berbagai rekaman rahasia kustom secara **100% lokal dan offline** di perangkat pemiliknya.

Berbeda dari *password manager* berbasis awan (*cloud*) yang mengharuskan pembuatan akun jarak jauh dan sinkronisasi server pihak ketiga, PAPIC Vault mengembalikan **kepemilikan data penuh (*local data sovereignty*)** kepada pengguna:
- Seluruh data disimpan terenkripsi di penyimpanan internal perangkat Android dan dilindungi oleh perangkat keras keamanan (**Android Keystore / TEE / StrongBox**).
- Organisasi data dirancang mengelilingi **Sistem Profil Keluarga (*Family Vault System*)**—memungkinkan satu pemilik perangkat mengelola ruang data terpisah untuk *"Saya"*, *"Ayah"*, *"Ibu"*, *"Pasangan"*, *"Anak"*, atau anggota keluarga lainnya tanpa tercampur.
- Pembukaan harian cepat dan ergonomis menggunakan **Biometrik Native (`BiometricPrompt`)** dan **PIN 6-Digit**, sementara portabilitas lintas perangkat dan pemulihan darurat dijamin oleh **12-Word Recovery Phrase (BIP39)** yang dipadukan dengan **Berkas Cadangan Terenkripsi (`.pvault`)** sepenuhnya secara offline.
- Tampilan aplikasi dirancang ulang secara menyeluruh dari nol mengikuti standar visual gelap premium pada `docs/design.md`—menghadirkan atmosfer *deep navy/obsidian* (`#070B12`) dengan pencahayaan *steel-blue* yang tenang, presisi, dan berwibawa.

---

## 2. Product Vision

> **"A Private Offline Vault for Personal and Family Data."**  
> Menjadi brankas digital pribadi dan keluarga paling tepercaya di Android yang menggabungkan kedaulatan data offline mutlak, kriptografi berlapis berstandar tinggi, dan pengalaman interaksi native kelas premium.

Karakter utama yang ingin diwujudkan:
1. **Brankas Pribadi Eksklusif, Bukan Website di Dalam APK:** Setiap gestur, transisi, *bottom sheet*, *keypad* PIN, dan *biometric prompt* dirancang khusus untuk ergonomi satu tangan di Android, bukan adaptasi *workstation sidebar* web.
2. **Ketenangan Tanpa Ketergantungan Server:** Aplikasi tetap berfungsi 100% meskipun tanpa sinyal seluler, tanpa Wi-Fi, atau bahkan puluhan tahun ke depan tanpa bergantung pada hidup-matinya server backend mana pun.
3. **Transparansi Keamanan yang Jujur:** Mengedukasi pengguna sejak pertama kali membuka aplikasi mengenai batas kriptografi, tanggung jawab menjaga *recovery phrase* secara fisik, dan pentingnya cadangan berkala.

---

## 3. Product Goals

| ID | Goal | Indikator Keberhasilan Terukur |
|---|---|---|
| **G1** | **Eliminasi Total Ketergantungan Cloud** | 0 dependensi ke Supabase/API eksternal; izin `android.permission.INTERNET` dihapus sepenuhnya dari `AndroidManifest.xml` final. |
| **G2** | **Keamanan Kriptografi Berlapis** | Enkripsi basis data penuh (SQLCipher AES-256) + enkripsi *envelope* AES-256-GCM per rahasia sensitif + pengikatan kunci perangkat keras Android Keystore. |
| **G3** | **Pengorganisasian Data Keluarga yang Rapi** | Pengguna dapat membuat, memilih, dan memisahkan catatan maupun kredensial antar-profil keluarga dalam ≤ 2 ketukan dari layar Home. |
| **G4** | **Akses Cepat & Pemulihan Offline Andal** | Pembukaan aplikasi via Biometrik selesai < 500 ms; *restore* cadangan `.pvault` dengan 12 kata berhasil memulihkan 100% profil, catatan, kredensial, dan lampiran di perangkat baru tanpa internet. |
| **G5** | **Kepatuhan 100% terhadap Design System** | Seluruh layar mematuhi token warna, tipografi, *spacing*, *effect budget*, dan *checklist* aksesibilitas pada `docs/design.md` tanpa *hardcoded values*. |

---

## 4. Target Users

1. **Pengelola Data Keluarga (Kepala Keluarga / Anak Dewasa):** Individu yang dipercaya menyimpan dan mengorganisasi data krusial anggota keluarga (NIK/KK orang tua, nomor rekening, polis/identitas anak, kontak darurat) di satu tempat aman.
2. **Pengguna Sadar Privasi (*Privacy-Conscious Professionals*):** Pengguna yang menolak mengunggah kata sandi bank, *seed phrase* kripto, atau foto identitas ke layanan *cloud* pihak ketiga.
3. **Investor Aset Digital & Pemilik Multi-Akun:** Pengguna yang membutuhkan penyimpanan terstruktur khusus untuk *wallet address*, *private key*, *seed phrase*, kredensial *exchange*, serta akun finansial dengan proteksi *re-authentication* ketat.

---

## 5. Product Principles

1. **Privacy First & Zero Telemetry:** Tanpa izin internet, tanpa *analytics*, tanpa *crash reporter* awan, tanpa pemanggilan *favicon* pihak ketiga. Apa yang diketik di PAPIC Vault tidak pernah meninggalkan perangkat kecuali dalam bentuk berkas cadangan terenkripsi atas perintah eksplisit pengguna.
2. **Security by Default, Honest by Design:** Semua data sensitif tertutup (*masked*) secara bawaan, *screenshot* diblokir (`FLAG_SECURE`), aplikasi mengunci diri saat berpindah ke latar belakang, dan aplikasi jujur menyatakan bahwa kehilangan perangkat sekaligus *recovery phrase* berarti data tidak dapat dipulihkan.
3. **Offline First & Local Ownership:** Seluruh siklus hidup data—inisialisasi, pencarian, pengeditan, penguncian, ekspor cadangan, hingga pemulihan—berjalan mandiri di atas perangkat pengguna.
4. **Native Android Craftsmanship:** Mematuhi konvensi Android modern (*Edge-to-Edge*, *Predictive Back*, `BiometricPrompt`, *Storage Access Framework*, `ClipDescription.EXTRA_IS_SENSITIVE`, *Dynamic Font Scaling* hingga 200%).
5. **Quiet Confidence (`design.md`):** Antarmuka gelap yang lapang, tenang, monokromatik dengan satu sumber cahaya *steel-blue* dari atas dan maksimal satu tombol primer putih solid per layar.

---

## 6. Existing Project Audit

Sebelum merancang arsitektur baru, dilakukan audit menyeluruh (*read-only*) terhadap seluruh *codebase* PAPIC Vault yang saat ini terbuka (`package.json`, `docs/`, `src/`, `public/`, `tests/`).

### 6.1 Struktur Proyek & Teknologi Saat Ini
- **Stack Saat Ini:** Single-Page Web Application berbasis **React 18.2 + Vite 8.0**, `react-router-dom` v6, `@supabase/supabase-js` v2.39, `motion` v12, `lucide-react`, dan CSS kustom (gaya *ArtCraft Workstation* dengan mode terang sebagai *default* di `index.html`).
- **Halaman & Rute Existing (`src/App.jsx`):**
  - `/login` (`Login.jsx`, `LoginTabs.jsx`, `LoginForm.jsx`, `SignupForm.jsx`, `ResetPasswordForm.jsx`) — Autentikasi akun Supabase + Google OAuth.
  - `/auth/callback` (`AuthCallback.jsx`) — Penanganan *redirect* OAuth.
  - `/verify-otp` (`OtpVerification.jsx`) — Verifikasi kode OTP 6 digit via email Supabase.
  - `/new-password` (`ResetPassword.jsx`) — Pembaruan password akun Supabase pasca-OTP.
  - `/brankas` (`PasswordVault.jsx`) — Halaman utama brankas dengan *WorkstationSidebar* kiri, *Breadcrumb* atas, *VaultGrid* tengah, *VaultInspector* drawer kanan, dan *VaultSecurityPanel*.
- **Dokumentasi di `docs/`:**
  1. `docs/design.md` — *PAPIC Vault Native Android Design System v1.0.0* (1.533 baris; SSOT visual gelap `#070B12`, token lengkap, namun mencatat pada §1.3 bahwa kode proyek belum diaudit saat dokumen dibuat).
  2. `docs/Referensi UI.png` — Referensi visual 6 layar mobile gelap premium (*Home*, *Queue*, *Team*, *Resume*, *Offer Detail*, *Remaining Time*) yang menjadi dasar atmosfer cahaya atas, kartu translusen, kartu fitur 2 kolom, dan tombol putih solid pada `design.md`.

### 6.2 Audit Sistem Autentikasi, Kriptografi & Keamanan Existing

| Sub-Sistem | Implementasi Saat Ini di Codebase | Temuan Audit & Celah Kritis |
|---|---|---|
| **Supabase Auth & Session (`AuthContext.jsx`)** | Login email/password, OTP email, Google OAuth, dan *stub* `signInWithWallet`. | **Celah Kritis #1 (Auth Bypass):** Pada `AuthContext.jsx` baris 82–93, jika koneksi ke Supabase gagal (`Failed to fetch` / `TypeError` / `ENOTFOUND`), sistem otomatis membuat *mock session* lokal `papic_local_user` di `localStorage` dengan `memberType: 'pro'` tanpa verifikasi kredensial apa pun. Selain itu, URL proyek Supabase di-*hardcode* sebagai fallback di `supabaseClient.js` baris 15. |
| **Enkripsi Vault (`brankasCrypto.js` & `useVault.js`)** | Menggunakan Web Crypto API: `DEK` acak AES-256-GCM yang dibungkus (*wrapped*) menggunakan kunci turunan PBKDF2-HMAC-SHA256 (310.000 iterasi, salt 32-byte, IV 12-byte). | Konsep dasar *DEK key-wrapping* sudah baik, namun `generateDEK` dan `importDEK` menyetel `extractable: true` sepanjang sesi di memori JS, dan metadata seperti `app_name`, `app_url`, nama folder, nama tag, serta `public_meta` tersimpan **plaintext** di tabel `vault_items`. |
| **Sistem PIN (`PinDots.jsx`, `useVault.js`)** | PIN 6 digit numerik; membungkus `DEK` ke `pin_wrapped_dek` menggunakan PBKDF2 310.000 iterasi + salt 32-byte. | Hanya dilindungi PBKDF2 tanpa pengikatan *hardware keystore*. Karena ruang kunci 6 digit hanya $10^6$ (1 juta kombinasi), salinan `pin_wrapped_dek` dari database dapat di-*brute-force* secara offline menggunakan GPU dalam hitungan menit/jam. |
| **Biometrik / Fingerprint** | **TIDAK TERSEDIA.** | Tidak ada WebAuthn, Passkey, maupun integrasi biometrik sama sekali di seluruh source code. |
| **Recovery Phrase 12 Kata (`brankasCrypto.js` baris 467)** | Memilih 12 kata acak dari `BIP39_WORDLIST` (2.048 kata Inggris di `wordlist.js`), lalu menurunkan kunci pembungkus `DEK` dengan PBKDF2. | **Celah Kritis #2 & #3:** (a) **Bukan BIP39 standar** karena tidak menghitung 4-bit SHA-256 *checksum* pada kata ke-12 (salah ketik tidak terdeteksi secara instan); (b) `SetupFlow.jsx` hanya memakai *checkbox* pengakuan tanpa kuis verifikasi urutan kata, serta menyediakan tombol **"Salin ke Clipboard"** untuk 12 kata; (c) `unlockWithRecoveryPhrase` di `useVault.js` baris 671–683 **tidak mencatat percobaan gagal** (`record_unlock_attempt` tidak dipanggil) dan menyimpan `recovery_hash` + `recovery_wrapped_dek` di server Supabase. |
| **Database & Skema (`database.sql` vs `useVault.js`)** | 5 tabel PostgreSQL dengan RLS `auth.uid() = user_id` (`vault_meta`, `vault_folders`, `vault_tags`, `vault_items`, `vault_item_tags`). | **Celah Kritis #4 (Schema Drift):** `database.sql` tidak sinkron dengan `useVault.js`! `database.sql` mendefinisikan `master_password_hash`, `master_password_salt`, `encryption_key_salt`, sedangkan `useVault.js` melakukan `INSERT` ke kolom `master_hash`, `master_salt`, `enc_salt`, `wrapped_dek`, `recovery_wrapped_dek`, `pin_wrapped_dek`, serta memanggil RPC `record_unlock_attempt`, `reset_failed_attempts`, `reset_user_vault`, dan tabel `profiles` (`useTierStatus.js`) yang **tidak ada** di `database.sql`. |
| **Privasi Jaringan (`urlSecurity.js`, `index.html`)** | Memuat Google Fonts dari CDN dan meresolusi ikon layanan melalui `https://www.google.com/s2/favicons?domain=...`. | **Celah Privasi #5:** Setiap kali pengguna membuka brankas, daftar domain akun yang disimpan pengguna bocor ke server Google S2 Favicon melalui request HTTP gambar. Selain itu, logo bank lokal `/banks/*.jpg` yang direferensikan di `brandLogoResolver.js` tidak ada di folder `public/`. |

### 6.3 Audit Fitur, UI & Bug Fungsional Existing

Temuan penting di mana tampilan UI tampak ada tetapi implementasinya rusak atau belum selesai:
1. **Bug Fatal Status Setup (`PasswordVault.jsx` baris 239 vs `useVault.js` baris 73):** `useVault.js` menyetel status `'setup'` ketika brankas belum dibuat, namun `PasswordVault.jsx` memeriksa `if (vault.status === 'not_setup')` dan memanggil prop `setupVaultWithRecoveryPhrase` yang tidak ada—menyebabkan pengguna baru gagal masuk ke alur inisialisasi dengan benar.
2. **Crash Runtime Menu Navigasi (`PasswordVault.jsx` baris 113 & 209–228):** Fungsi `handleResetVault` dan `OverflowMenu` memanggil `setActiveFilter(...)` serta `setSecuritySubTab(...)` yang **tidak pernah didefinisikan** (`ReferenceError` saat diklik).
3. **Generator Password Menghasilkan String Kosong (`VaultInspector.jsx` baris 111):** Memanggil `generatePassword({ length: 16, ... })` (mengirim objek ke parameter pertama `length` yang mengharapkan `number`), sehingga `password.length < length` bernilai `false` dan mengembalikan `""`.
4. **Form Kategori Kredensial Belum Diimplementasikan (`VaultInspector.jsx` baris 185–344):** Walaupun pemilih kategori menampilkan tombol *Sandi*, *Kartu*, *Wallet*, *Identitas*, dan *Catatan*:
   - Hanya tipe `password` dan `wallet` yang memiliki input form! Tipe **Kartu (`card`)** dan **Identitas (`personal`)** sama sekali tidak memiliki field input maupun tampilan detail di UI.
   - Tipe **Wallet (`wallet`)** langsung *crash* (`ReferenceError: getWalletIcon is not defined` pada baris 322 karena lupa diimpor).
   - Tombol **Catatan** mengirim `item_type: 'document'`, yang ditolak oleh constraint PostgreSQL `CHECK (item_type IN ('password', 'card', 'wallet', 'seed', 'secure_note', 'personal'))`.
5. **Kerusakan Fitur Backup & Restore (`VaultSecurityPanel.jsx` baris 188–190 & 292–294):**
   - Saat **Ekspor**, kode memeriksa `if (item.payload)` padahal baris mentah database menyimpan `enc_payload` dan `iv_payload`, lalu memanggil `decryptPayload(item.payload, key)` dengan 2 argumen (seharusnya 3 argumen: `encPayload, ivPayload, key`). Akibatnya seluruh data *wallet*, *seed*, *identitas*, dan *catatan* hilang dari file backup!
   - Saat **Impor**, kode menyimpan objek ke kolom `encryptedItem.payload` yang tidak ada di tabel `vault_items`, serta mengabaikan relasi folder dan tag.
6. **Ketergantungan Web API & Pola UI Desktop:** Mengandalkan `window.localStorage`, `sessionStorage`, `navigator.clipboard`, `window.confirm`, `URL.createObjectURL`, `beforeinstallprompt` PWA (`sw.js` mereferensikan `/manifest.json` yang juga tidak ada), *Workstation Sidebar* desktop 1024px, tabel multi-kolom (`VaultListItem`), *hover action bar*, *right-click context menu*, dan *paywall* kuota (`QuotaPaywallModal`, `useTierStatus`).

### 6.4 Matriks Disposisi Komponen Existing Menuju Native Android Offline

| Elemen Existing | Disposisi | Alasan & Perlakuan pada PAPIC Vault Baru |
|---|---|---|
| Konsep *Envelope Encryption* (`DEK` + Key Wrapping + AES-256-GCM) | **Dipertahankan & Diperkuat (Konsep)** | Diterjemahkan ke Kotlin menggunakan Android Keystore + Argon2id + SQLCipher + Tink/Javax Crypto. |
| Daftar kata BIP39 (`wordlist.js`) & aset ikon jaringan kripto (`src/assets/Icon-Network/*.jpg`) | **Dimigrasikan ke Resource Android** | Wordlist BIP39 resmi 2.048 kata (dengan *checksum* SHA-256 asli) dan ikon jaringan/monogram dibundel offline di `res/raw` & `res/drawable`. |
| Fitur Auto-lock, Clipboard Auto-clear, Password Generator, Folder/Tag, Favorit/Pin | **Dibuat Ulang Native** | Diimplementasikan ulang secara native Android (`ProcessLifecycleOwner`, `ClipboardManager` Android 13+ *sensitive flag*, Room DAO). |
| Supabase Auth, OTP Email, Google OAuth, SIWE Wallet Auth, RLS, `useTierStatus`, `QuotaPaywallModal` | **Dihapus Sepenuhnya** | Produk beralih menjadi 100% *Personal Offline Vault* milik pribadi tanpa akun cloud dan tanpa batasan kuota/langganan. |
| Seluruh UI Web (`WorkstationSidebar`, *ArtCraft* light theme, breadcrumb, split drawer, CSS OKLCH oranye/ungu) | **Diganti Total** | Diganti 100% dengan komponen **Jetpack Compose** yang mengimplementasikan token gelap atmosferik `docs/design.md`. |

---

## 7. Product Scope (In-Scope v1.0)

1. **First-Time Privacy & Risk Onboarding:** Alur edukasi privasi transparan + pertanyaan konfirmasi risiko interaktif sebelum pembuatan brankas.
2. **Autentikasi Lokal Berlapis:** Setup & unlock dengan **PIN 6-Digit**, **Biometrik Native Android (`BiometricPrompt` Class 3 Strong)**, penguncian otomatis (*auto-lock* & *background lock*), pembatasan percobaan gagal (*exponential cooldown*), dan *re-authentication* untuk tindakan sensitif.
3. **12-Word Recovery Phrase (Standar BIP39):** Pembangkitan 128-bit entropi CSPRNG + 4-bit checksum → 12 kata, tampilan aman anti-*screenshot*, kuis verifikasi urutan kata, pemulihan lupa PIN lokal, rotasi phrase, dan kunci dekripsi cadangan portabel.
4. **Family Vault System:** Manajemen multi-profil anggota keluarga (*Saya, Ayah, Ibu, Adik, Pasangan, Kustom*) dengan pemisahan data ketat per profil, indikator jumlah data, avatar/monogram, dan proteksi penghapusan profil.
5. **Personal Notes per Profil:** Catatan pribadi terenkripsi dengan judul, isi panjang, kategori, tag, favorit, sematan (*pin*), pencarian instan, dan pengurutan.
6. **Credential & Sensitive Information Vault (6 Kategori Terstruktur + Lampiran Lokal):**
   - *Personal Identity* (NIK, KK, KTP, Paspor, SIM, NPWP/BPJS, dll.)
   - *Banking & Financial* (Rekening, Kartu Debit/Kredit, Masa Berlaku, CVV, PIN ATM/M-Banking, dll.)
   - *Account & Login* (Email, Username, Password + Generator, Website/Aplikasi, 2FA Secret/Recovery Codes)
   - *Crypto & Digital Wallet* (Nama Wallet, Jaringan, Public Address, Private Key, Seed Phrase, Akun Exchange)
   - *Personal Information* (Telepon, Alamat Lengkap, Kontak Darurat, Golongan Darah/Medis, Catatan Keluarga)
   - *Custom Secure Records* (Kategori buatan pengguna dengan definisi field dinamis bertipe)
   - *Encrypted Local Attachments* (Foto/PDF dokumen penting seperti KTP/KK per item, terenkripsi penuh di penyimpanan internal aplikasi).
7. **Pencarian Offline, Favorit, Kategori & Tag:** Pencarian lintas judul/metadata/tag secara instan di dalam profil aktif (dan opsi global) tanpa internet.
8. **Encrypted Offline Backup & Restore (`.pvault`):** Ekspor arsip tunggal terenkripsi AES-256-GCM ke lokasi pilihan pengguna via Android *Storage Access Framework (SAF)* dan pemulihan penuh menggunakan 12 kata *Recovery Phrase* (mode *Restore Baru*, *Replace*, atau *Merge* aman).
9. **UI/UX Native Android sesuai `docs/design.md`:** Implementasi penuh sistem desain gelap atmosferik di Jetpack Compose beserta perlindungan privasi layar (`FLAG_SECURE`, *Recent Apps veil*, *masked fields*, *clipboard auto-clear*).

---

## 8. Out of Scope (v1.0)

1. **Sinkronisasi Cloud Otomatis & Backend Jarak Jauh:** Tidak ada integrasi Supabase, Firebase, Google Drive API otomatis, atau WebDAV. (Pengguna tetap dapat menyimpan berkas `.pvault` terenkripsi secara manual ke folder/USB/penyimpanan pilihan mereka melalui pemilih berkas Android SAF).
2. **Layanan Autofill Sistem Android (`AutofillService`) & Browser Extension:** Ditangguhkan ke versi masa depan (v1.1+) untuk menjaga permukaan serangan (*attack surface*) IPC tetap minimal pada rilis fondasi v1.0.
3. **Kolaborasi Multi-Perangkat Real-Time:** Profil keluarga dikelola secara terpusat di perangkat pemilik brankas, bukan sinkronisasi *peer-to-peer* antar-ponsel.
4. **Mode Terang (*Light Theme*):** Sesuai `docs/design.md §3.4`, PAPIC Vault v1.0 adalah **dark-only**.
5. **Platform iOS, Desktop, atau Web:** Fokus eksklusif pada kualitas Native Android terbaik; aplikasi web lama dipensiunkan sebagai prototipe historis.
6. **Telemetri, Analytics, Iklan, atau Sistem Berlangganan (*Paywall*):** Seluruh fitur terbuka penuh untuk pemilik perangkat tanpa kuota item.

---

## 9. User Personas

### Persona 1 — Rahmat (34 Tahun, Kepala Keluarga & Profesional IT)
- **Konteks:** Menyimpan ratusan kredensial kerja, 3 rekening bank, 2 *wallet* kripto, sekaligus dipercaya menyimpan nomor NIK, KK, BPJS, paspor, dan rekening milik istri, anak, serta kedua orang tuanya.
- **Masalah Saat Ini:** Mencampur data keluarga di aplikasi catatan biasa atau *chat* WhatsApp terasa sangat berisiko; memakai *cloud password manager* membuatnya khawatir jika server pihak ketiga diretas atau langganan berakhir.
- **Kebutuhan di PAPIC Vault:** Pemisahan profil keluarga yang jelas (*Saya, Istri, Anak, Ayah, Ibu*), tanpa akses internet sama sekali, buka cepat dengan sidik jari, dan backup terenkripsi ke *flashdisk* USB-C setiap bulan.

### Persona 2 — Nadia (27 Tahun, Desainer Independen & Investor Kripto)
- **Konteks:** Memiliki beberapa *seed phrase* 12/24 kata, *private key*, akun *exchange*, kartu debit digital, dan dokumen pajak/identitas penting.
- **Masalah Saat Ini:** Form *password manager* standar memaksakan kolom *Username/Password* yang canggung untuk menyimpan *wallet address*, jaringan blockchain, atau data KTP/SIM.
- **Kebutuhan di PAPIC Vault:** Form spesifik untuk setiap jenis data, proteksi ekstra (*re-auth*) sebelum *seed phrase* ditampilkan di layar, serta antarmuka gelap minimalis yang elegan dan bebas gangguan visual.

---

## 10. User Stories

| ID | Sebagai... | Saya ingin... | Sehingga... | Prioritas |
|---|---|---|---|---|
| **US-01** | Pengguna baru | Membaca penjelasan jujur tentang batas keamanan & mengonfirmasi pemahaman risiko sebelum membuat brankas | Saya paham tanggung jawab menjaga *recovery phrase* dan salinan fisik dokumen kritis | P0 |
| **US-02** | Pemilik perangkat | Membuat PIN 6 digit dan mengaktifkan sidik jari saat setup awal | Saya bisa membuka brankas dalam hitungan detik setiap hari | P0 |
| **US-03** | Pemilik perangkat | Menerima dan memverifikasi 12 kata *Recovery Phrase* saat inisialisasi | Saya memiliki kunci pemulihan offline jika lupa PIN atau berganti ponsel | P0 |
| **US-04** | Pengelola keluarga | Membuat profil terpisah untuk *Saya*, *Ayah*, *Ibu*, dan *Adik* di Home | Catatan dan kredensial setiap anggota keluarga rapi dan tidak tercampur | P0 |
| **US-05** | Pengguna | Menyimpan data identitas (NIK/KK/KTP/Paspor), rekening/kartu bank, login akun, dan *wallet* kripto dengan form khusus | Setiap jenis informasi tersimpan sesuai struktur aslinya dan mudah disalin per bagian | P0 |
| **US-06** | Pengguna | Membuat kategori & field kustom sendiri (*Custom Secure Record*) | Informasi unik keluarga (mis. nomor sertifikat rumah, kode brankas fisik, lisensi) tetap tertampung rapi | P1 |
| **US-07** | Pengguna | Melampirkan foto/scan KTP atau dokumen PDF secara terenkripsi pada catatan/identitas | Saya dapat melihat salinan visual dokumen penting keluarga saat darurat tanpa menyimpannya terbuka di Galeri | P1 |
| **US-08** | Pengguna | Menulis catatan pribadi berformat rapi dengan kategori, tag, dan tanda favorit per profil | Informasi naratif penting mudah ditemukan kembali lewat pencarian offline | P0 |
| **US-09** | Pengguna | Agar nomor kartu, password, dan *private key* selalu tertutup secara default serta meminta autentikasi ulang untuk data sangat rahasia | Orang di sekitar saya tidak bisa mengintip kredensial sensitif saat layar terbuka | P0 |
| **US-10** | Pemilik perangkat | Mengekspor seluruh isi brankas ke satu file cadangan terenkripsi (`.pvault`) ke penyimpanan pilihan / USB OTG | Saya punya salinan aman di luar ponsel jika ponsel hilang atau rusak | P0 |
| **US-11** | Pemilik perangkat baru | Memilih file `.pvault` saat instalasi baru dan memasukkan 12 kata *Recovery Phrase* | Seluruh profil keluarga, catatan, kredensial, dan lampiran pulih utuh tanpa koneksi internet | P0 |
| **US-12** | Pengguna yang lupa PIN | Mereset PIN aplikasi menggunakan 12 kata *Recovery Phrase* tanpa kehilangan data lokal | Saya dapat mengakses kembali brankas lokal meskipun lupa PIN 6 digit | P0 |

---

## 11. Functional Requirements

Seluruh kebutuhan fungsional inti dispesifikasikan secara terukur agar dapat langsung diimplementasikan oleh *engineer* dan diuji oleh *QA*. Detail arsitektur per domain dijabarkan lebih lanjut pada §12–§23.

### REQ-001 — First-Time Privacy Disclaimer & Risk Onboarding
- **Feature Name:** Onboarding Transparansi Privasi & Konfirmasi Risiko
- **Description:** Rangkaian layar wajib pada peluncuran pertama sebelum pembuatan PIN/brankas yang menjelaskan sifat penyimpanan offline dan meminta persetujuan aktif pengguna atas 5 prinsip keamanan.
- **User Story:** US-01
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. Saat aplikasi belum memiliki brankas aktif, layar awal menampilkan opsi utama **"Buat Brankas Baru"** dan aksi sekunder **"Pulihkan dari Cadangan (.pvault)"**.
  2. Kedua jalur wajib melewati layar *Privacy & Security Disclaimer* dan *Interactive Risk Acknowledgement* terlebih dahulu.
  3. Tombol lanjut ke pembuatan PIN terkunci (*disabled*) hingga seluruh butir pernyataan risiko dicentang aktif oleh pengguna.
  4. Setelah inisialisasi selesai, status onboarding disimpan sehingga peluncuran berikutnya langsung menampilkan layar *Unlock*, namun dokumen keamanan tetap dapat dibaca ulang melalui *Settings > Informasi Keamanan & Privasi*.
- **Validation Rules:** Seluruh 5 item konfirmasi risiko wajib bernilai `true`; tidak ada tombol *"Centang Semua Sekaligus"* agar pengguna membaca tiap poin secara sadar.
- **Error Conditions:** Jika aplikasi ditutup paksa di tengah onboarding sebelum brankas difinalisasi, tidak ada state setengah-jadi yang tersimpan; peluncuran ulang mengulang dari awal secara bersih.
- **Security Considerations:** Jangan pernah mengklaim keamanan 100% absolut; catat versi disclaimer & waktu persetujuan secara lokal di metadata brankas.
- **Acceptance Criteria:**
  - [ ] Pengguna baru tidak dapat mencapai layar pembuatan PIN atau Home tanpa menyelesaikan seluruh 5 konfirmasi risiko.
  - [ ] Pengguna yang sudah menyelesaikan setup langsung diarahkan ke layar Unlock pada peluncuran berikutnya.
  - [ ] Halaman *Informasi Keamanan & Privasi* dapat dibuka kapan saja dari menu Pengaturan.

### REQ-002 — PIN Authentication, Rate Limiting & Auto-Lock
- **Feature Name:** Autentikasi PIN 6-Digit & Penguncian Otomatis
- **Description:** Mekanisme autentikasi utama pemilik perangkat menggunakan PIN numerik 6 digit melalui *custom keypad* native dengan pembatasan percobaan gagal dan penguncian otomatis berbasis siklus hidup aplikasi.
- **User Story:** US-02
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. Saat setup, pengguna memasukkan 6 digit PIN pada *custom keypad* lalu mengonfirmasi ulang 6 digit yang sama.
  2. Saat unlock, begitu digit ke-6 diketik, sistem langsung memvalidasi dan membuka kunci `DEK` melalui *Slot PIN* (Argon2id + Android Keystore).
  3. Aplikasi mengunci brankas (menghapus `DEK` dari RAM) secara otomatis ketika: (a) tombol Kunci Cepat ditekan, (b) layar ponsel mati, (c) aplikasi berada di background melebihi ambang *grace period* (default: **Segera / 0 detik**, dapat diatur 0 dtk / 15 dtk / 30 dtk / 1 mnt), atau (d) tidak ada interaksi sentuh selama *inactivity timeout* (default: **3 menit**, opsi: 1 / 3 / 5 / 10 menit).
- **Validation Rules:**
  - Panjang tetap **6 digit numerik** (`0–9`).
  - Saat pembuatan PIN, tolak pola sangat lemah yang mudah ditebak (*warning* atau blokir pola sekuensial `123456`, `654321`, dan pengulangan tunggal `000000`–`999999`).
- **Error Conditions & Cooldown Policy:**
  - Percobaan gagal 1–4: tampilkan sisa percobaan sebelum *cooldown* + getaran *haptic* `REJECT` + animasi guncang halus pada indikator titik PIN.
  - Percobaan gagal ke-5: *cooldown* **30 detik** (gunakan `SystemClock.elapsedRealtime()` + timestamp monotonik terenkripsi agar kebal terhadap manipulasi jam sistem).
  - Percobaan gagal ke-6–7: *cooldown* **2 menit**.
  - Percobaan gagal ke-8–9: *cooldown* **10 menit**.
  - Percobaan gagal ke-10+: *cooldown* **30 menit** per percobaan berikutnya, disertai penonaktifan sementara biometrik hingga PIN atau *Recovery Phrase* berhasil diverifikasi.
- **Security Considerations:** PIN tidak pernah disimpan dalam bentuk plaintext; verifikasi dan *unwrapping* diikat pada kunci perangkat keras Android Keystore agar kebal *brute-force* offline jika berkas aplikasi disalin paksa.
- **Acceptance Criteria:**
  - [ ] Pembuatan PIN menolak ketidaksesuaian konfirmasi dan pola berulang tunggal (`111111`).
  - [ ] Mengubah jam perangkat maju 1 hari tidak melewati timer *cooldown* percobaan gagal.
  - [ ] Saat aplikasi terkunci, `ByteArray` kunci `DEK` di memori telah di-*zero-fill* (`fill(0)`).

### REQ-003 — Native Biometric Authentication (`BiometricPrompt`)
- **Feature Name:** Pembukaan Kunci & Re-Autentikasi Biometrik Native
- **Description:** Integrasi `androidx.biometric.BiometricPrompt` menggunakan `BIOMETRIC_STRONG` (Class 3) yang terikat secara kriptografis ke `CryptoObject` Android Keystore.
- **User Story:** US-02, US-09
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. Jika perangkat memiliki sensor biometrik Class 3 yang terdaftar, aplikasi menawarkan aktivasi biometrik setelah setup PIN (atau di *Security Settings*).
  2. Saat layar Unlock terbuka dan biometrik aktif serta tidak sedang dalam status *lockout*, `BiometricPrompt` dipicu otomatis dengan tombol tindakan negatif **"Gunakan PIN"**.
  3. Pengguna selalu dapat membatalkan dialog biometrik dan kembali ke *PIN Keypad* kapan saja.
- **Validation Rules:** Hanya mengizinkan `BiometricManager.Authenticators.BIOMETRIC_STRONG` untuk operasi `CryptoObject` pembuka `DEK` (data sidik jari/wajah diproses murni oleh OS Android/TEE, bukan aplikasi).
- **Error Conditions:**
  - `ERROR_LOCKOUT` / `ERROR_LOCKOUT_PERMANENT` (5× gagal biometrik di level OS): nonaktifkan pemicu biometrik otomatis dan arahkan langsung ke input PIN 6-digit dengan pesan jelas.
  - `KeyPermanentlyInvalidatedException` (sidik jari baru ditambahkan di Pengaturan Android): hapus *Slot Biometrik* lama secara aman, minta pengguna masuk dengan PIN 6-digit, lalu tawarkan pengaktifan ulang biometrik.
  - `BIOMETRIC_ERROR_NONE_ENROLLED` / `NO_HARDWARE`: sembunyikan atau *disable* toggle biometrik di Pengaturan dengan keterangan status perangkat.
- **Security Considerations:** Wajib `setInvalidatedByBiometricEnrollment(true)` agar penambahan sidik jari pihak lain di pengaturan sistem otomatis membatalkan akses biometrik ke brankas sampai pemilik memverifikasi PIN aplikasi.
- **Acceptance Criteria:**
  - [ ] Unlock biometrik membuka `DEK` melalui `BiometricPrompt.CryptoObject` dalam < 500 ms setelah sensor mengenali sidik jari.
  - [ ] Penambahan sidik jari baru pada OS memaksa fallback ke PIN aplikasi dan membatalkan kunci biometrik lama.
  - [ ] Perangkat tanpa sensor biometrik tetap berjalan mulus 100% menggunakan PIN tanpa *crash*.

### REQ-004 — 12-Word Recovery Phrase Generation, Verification & Recovery
- **Feature Name:** Sistem Recovery Phrase 12 Kata (BIP39)
- **Description:** Pembangkitan, verifikasi kepemilikan, pemulihan lupa PIN lokal, rotasi phrase, dan pembukaan cadangan terenkripsi menggunakan 12 kata standar BIP39.
- **User Story:** US-03, US-11, US-12
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. Sistem membangkitkan 128-bit entropi dari `SecureRandom`, menghitung 4-bit SHA-256 *checksum*, dan memetakannya menjadi 12 kata berurutan dari daftar 2.048 kata BIP39 resmi.
  2. Layar menampilkan 12 kata bernomor `01`–`12` di balik tabir privasi (*tap/hold to reveal*), dengan `FLAG_SECURE` aktif dan **tanpa tombol Copy ke Clipboard**.
  3. Tahap verifikasi mewajibkan pengguna memasukkan/memilih kata yang tepat untuk minimal **4 posisi indeks acak** (misal kata ke-2, ke-5, ke-9, dan ke-12) sebelum brankas difinalisasi.
  4. Jika lupa PIN pada perangkat yang sama, pengguna dapat memasukkan 12 kata untuk membuka kembali `DEK` dari *Slot Recovery* dan membuat PIN baru.
- **Validation Rules:** Setiap kata divalidasi terhadap kamus BIP39 (*autocomplete* offline lokal setelah 2 huruf diketik), total tepat 12 kata, huruf kecil ternormalisasi NFKD, dan validasi *checksum* 4-bit wajib lulus sebelum menjalankan KDF berat (Argon2id).
- **Error Conditions:**
  - Kata di luar daftar BIP39: tandai slot kata spesifik dengan status *error* inline.
  - Checksum BIP39 tidak valid: tolak instan (< 5 ms) dengan pesan *"Urutan atau ejaan salah satu dari 12 kata tidak valid"*.
  - Checksum valid tetapi tag autentikasi GCM gagal: tampilkan *"Recovery phrase tidak cocok dengan brankas/berkas cadangan ini"* dan terapkan *rate-limit* percobaan pemulihan.
- **Security Considerations:** 12 kata tidak pernah disimpan di database, SharedPreferences, log, maupun dikirim ke jaringan; *array* karakter/byte kata langsung dibersihkan dari memori begitu `RKEK` selesai diturunkan.
- **Acceptance Criteria:**
  - [ ] 100% mnemonic yang dihasilkan lulus uji vektor standar BIP39 (128-bit entropy + 4-bit SHA-256 checksum).
  - [ ] Pengguna tidak dapat melewati langkah setup tanpa menjawab benar kuis verifikasi posisi kata.
  - [ ] Screenshot pada layar Recovery Phrase diblokir oleh sistem Android (`FLAG_SECURE`).

### REQ-005 — Family Profile Management
- **Feature Name:** Organisasi Ruang Brankas Keluarga (*Family Profiles*)
- **Description:** Pembuatan, pemilihan, pengeditan, dan penghapusan profil anggota keluarga untuk memisahkan seluruh catatan dan kredensial secara ketat.
- **User Story:** US-04
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. Saat brankas pertama kali dibuat, sistem otomatis membuat profil utama **"Saya"** (dapat diubah namanya).
  2. Pengguna dapat menambahkan profil keluarga baru (mis. *Ayah, Ibu, Pasangan, Kakak, Adik, Anak*) dengan nama, peran/label hubungan, ikon/monogram avatar, dan opsional foto lokal terenkripsi.
  3. Di layar Home, pengguna melihat ringkasan seluruh profil beserta jumlah catatan & kredensial masing-masing, serta indikator jelas profil mana yang sedang aktif.
  4. Berpindah profil langsung memfilter seluruh layar *Notes*, *Credentials*, *Favorites*, dan pembuatan item baru ke dalam konteks profil aktif tersebut.
- **Validation Rules:** Nama profil wajib diisi (1–40 karakter), unik (tidak boleh duplikat persis *case-insensitive*). Minimal harus tersisa 1 profil aktif di brankas.
- **Error Conditions:**
  - Mencoba menghapus satu-satunya profil terakhir: ditolak dengan pesan informatif.
  - Menghapus profil yang berisi data (> 0 catatan/kredensial): wajib menampilkan dialog destruktif yang menyebutkan jumlah item terdampak (mis. *"Hapus profil Ayah beserta 8 kredensial dan 4 catatan?"*), mewajibkan *re-authentication* (PIN/Biometrik) **dan** mengetik ulang nama profil secara persis.
- **Security Considerations:** Setiap tabel data memiliki foreign key `profile_id` wajib; kueri DAO mengisolasi data berdasarkan `profile_id` dan menyertakan `profile_id` ke dalam *Associated Authenticated Data (AAD)* AES-GCM pada field rahasia.
- **Acceptance Criteria:**
  - [ ] Data yang dibuat di profil *"Ayah"* tidak pernah muncul saat pengguna membuka daftar catatan atau kredensial profil *"Ibu"*.
  - [ ] Penghapusan profil non-kosong gagal jika pengguna belum melakukan re-autentikasi dan mengetik nama profil dengan benar.

### REQ-006 — Personal Notes System
- **Feature Name:** Catatan Pribadi Terenkripsi per Profil
- **Description:** CRUD lengkap untuk catatan teks sensitif milik masing-masing profil keluarga dengan kategori, tag, pencarian, penyematan (*pin*), dan tanda favorit.
- **User Story:** US-08
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. Pengguna membuat catatan dengan judul, isi multi-baris panjang, pemilihan kategori (mis. *Umum, Keluarga, Kesehatan, Properti, Hukum, Darurat, Kustom*), multi-tag, status *Favorit*, status *Sematkan di Atas*, serta opsi kunci *Re-auth untuk Membuka*.
  2. Daftar catatan menampilkan judul, cuplikan isi 2 baris (atau tersembunyi `••••••` jika catatan ditandai *Rahasia Tingkat Tinggi*), kategori, tag, dan *timestamp* pembaruan.
  3. Mendukung pengurutan berdasarkan *Terbaru Diperbarui*, *Terbaru Dibuat*, dan *Abjad (A–Z)*, dengan catatan berstatus *Pinned* selalu di urutan teratas.
- **Validation Rules:** Judul catatan 1–120 karakter (jika dikosongkan, ambil baris pertama isi maks. 40 karakter atau *"Catatan Tanpa Judul"*); panjang isi hingga 100.000 karakter.
- **Error Conditions:** Jika pengguna menekan tombol kembali saat ada perubahan belum disimpan (*dirty state*), tampilkan dialog konfirmasi *"Simpan perubahan atau buang?"*.
- **Security Considerations:** Seluruh tabel catatan berada di dalam database SQLCipher terenkripsi; catatan berlabel *Sangat Rahasia* mengenkripsi isi teksnya lagi di level aplikasi dengan kunci `DEK` dan mewajibkan re-autentikasi sebelum isi ditampilkan.
- **Acceptance Criteria:**
  - [ ] Catatan baru tersimpan secara atomik, menampilkan waktu dibuat & diperbarui yang akurat, dan langsung dapat dicari secara offline.
  - [ ] Gestur *Back* pada editor catatan yang telah diubah memunculkan konfirmasi pencegahan kehilangan ketikan.

### REQ-007 — Multi-Category Credential & Sensitive Information Vault
- **Feature Name:** Penyimpanan Terstruktur 6 Kategori Kredensial + Custom Records
- **Description:** Pengelolaan informasi sensitif dengan skema input, validasi, format tampilan tersembunyi (*masking*), dan tombol salin spesifik untuk 6 kategori: *Personal Identity*, *Banking & Financial*, *Account & Login*, *Crypto & Digital Wallet*, *Personal Information*, dan *Custom Secure Records*.
- **User Story:** US-05, US-06
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. Saat menambah kredensial, pengguna memilih kategori dari *Bottom Sheet* pemilih tipe; form otomatis menampilkan struktur field khusus kategori tersebut (lihat spesifikasi lengkap field di §14).
  2. Tampilan detail menampilkan setiap field dalam kartu terstruktur: nilai non-sensitif tampil rapi, nilai sensitif tampil tersembunyi (`•••• •••• •••• 4821` untuk kartu/rekening atau `••••••••••••` untuk sandi/private key) dengan tombol *Tampilkan/Sembunyikan* dan *Salin*.
  3. Dilengkapi *Password & Passphrase Generator* offline kustom (panjang 8–64 karakter, huruf besar/kecil, angka, simbol, estimasi entropi) langsung di dalam form.
- **Validation Rules:** Judul record wajib diisi (1–100 karakter); minimal 1 field utama terisi; validasi format bantu non-blokir (mis. peringatan jika panjang NIK ≠ 16 digit atau format tanggal kedaluwarsa kartu `MM/YY` tidak valid, namun tetap mengizinkan penyimpanan dokumen asing/khusus jika dikonfirmasi).
- **Error Conditions:** Kegagalan dekripsi field individu menampilkan penanda integritas rusak tanpa membuat seluruh aplikasi *crash*.
- **Security Considerations:** Setiap field bertingkat sensitivitas *Critical* (*Private Key*, *Seed Phrase*, *CVV*, *PIN Bank*) dienkripsi per-field dengan AES-256-GCM + AAD (`record_id || profile_id || field_key`) dan mewajibkan *re-authentication* sebelum dibuka atau disalin.
- **Acceptance Criteria:**
  - [ ] Keenam kategori memiliki form input spesifik (bukan satu form generik tunggal).
  - [ ] Pengguna dapat membuat kategori kustom baru dan menambahkan field bertipe (*Teks, Rahasia, Angka, Tanggal, Multi-baris, URL*) secara dinamis.
  - [ ] Password generator menghasilkan string acak bebas *modulo bias* sesuai panjang dan karakter yang dipilih.

### REQ-008 — Encrypted Document & Photo Attachments
- **Feature Name:** Lampiran Dokumen/Foto Lokal Terenkripsi
- **Description:** Kemampuan melampirkan berkas gambar (JPG/PNG/WEBP, mis. scan KTP/KK/Kartu) atau dokumen PDF pada item kredensial maupun catatan secara terenkripsi di penyimpanan internal.
- **User Story:** US-07
- **Priority:** **P1 (High)**
- **Expected Behavior:**
  1. Pengguna memilih file melalui Android *Photo Picker* atau *Storage Access Framework* (`ACTION_OPEN_DOCUMENT`) tanpa meminta izin `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` luas.
  2. File dibaca sebagai *stream*, dienkripsi secara *chunked* (`AES256_GCM_HKDF_4KB` melalui Google Tink `StreamingAead`), dan disimpan di direktori privat aplikasi (`filesDir/vault_blobs/`).
  3. Pratinjau gambar atau PDF dirender langsung di memori (*in-memory stream*) tanpa pernah menulis file hasil dekripsi sementara ke folder publik/cache terbuka.
- **Validation Rules:** Tipe diizinkan: `image/jpeg`, `image/png`, `image/webp`, `application/pdf`; batas ukuran per lampiran **maks. 15 MB**; maks. 5 lampiran per record.
- **Error Conditions:** Ukuran file > 15 MB atau ruang penyimpanan perangkat tersisa < 50 MB ditolak dengan pesan inline jelas sebelum proses enkripsi dimulai.
- **Security Considerations:** Nama file asli, tipe MIME, dan ukuran asli disimpan di dalam database terenkripsi; nama file fisik di disk berupa UUID acak `.enc` tanpa ekstensi asli.
- **Acceptance Criteria:**
  - [ ] File lampiran di direktori `filesDir/vault_blobs/` berupa *ciphertext* murni yang tidak dapat dibuka oleh aplikasi galeri atau *file manager* bahkan pada perangkat *rooted*.
  - [ ] Lampiran ikut terkemas dan pulih utuh dalam proses Backup & Restore `.pvault`.

### REQ-009 — Offline Encrypted Backup & Restore (`.pvault`)
- **Feature Name:** Ekspor & Pemulihan Cadangan Terenkripsi Offline
- **Description:** Pengemasan seluruh profil keluarga, catatan, kredensial, kategori kustom, tag, dan lampiran ke dalam satu berkas `.pvault` terenkripsi yang hanya dapat didekripsi menggunakan 12 kata *Recovery Phrase*.
- **User Story:** US-10, US-11
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. **Backup:** Meminta re-autentikasi PIN/Biometrik → mengemas seluruh database & *blobs* + manifest integritas SHA-256 → mengenkripsi dengan kunci turunan yang terikat ke *Slot Recovery* (sehingga dapat dibuka dengan 12 kata tanpa perlu mengetik 12 kata saat membuat backup) → menyimpan ke lokasi pilihan via SAF (`papic-vault-backup-YYYYMMDD-HHmm.pvault`) → memperbarui indikator *"Backup Terakhir"* di aplikasi.
  2. **Restore (Instalasi Baru):** Memilih berkas `.pvault` via SAF → memasukkan 12 kata *Recovery Phrase* → memvalidasi header, versi skema, tag GCM, dan manifest integritas → memulihkan seluruh data secara atomik → mengarahkan pengguna membuat PIN 6-digit lokal baru & aktivasi biometrik.
  3. **Restore (Aplikasi Sudah Berisi Data):** Menampilkan pratinjau isi cadangan (jumlah profil, catatan, kredensial, tanggal ekspor) dan mewajibkan pengguna memilih secara eksplisit antara **"Gabungkan Tanpa Menimpa (Merge)"** atau **"Ganti Seluruh Brankas Saat Ini (Replace — butuh konfirmasi ketik GANTI)"**.
- **Validation Rules:** Magic bytes header `PVLT`, versi format didukung, ruang kosong disk ≥ $2.2 \times$ ukuran berkas cadangan untuk ekstraksi atomik aman.
- **Error Conditions:** Menangani secara spesifik 9 kondisi kegagalan: berkas rusak/terpotong, *phrase* salah, format bukan `.pvault`, versi cadangan dari aplikasi lebih baru yang tidak kompatibel, cadangan kosong, ruang penyimpanan kurang, pembatalan pengguna di tengah proses, konflik UUID saat *merge*, dan kegagalan I/O USB OTG tercabut.
- **Security Considerations:** Proses *restore* dijalankan di direktori/transaksi *staging* terisolasi; jika terjadi kegagalan di byte terakhir sekalipun, data lama yang sudah ada tidak pernah rusak (*atomic swap/rollback*).
- **Acceptance Criteria:**
  - [ ] Modifikasi 1 byte saja pada bagian header maupun *ciphertext* berkas `.pvault` terdeteksi oleh tag autentikasi AES-GCM dan membatalkan *restore* 100%.
  - [ ] Berkas `.pvault` yang dibuat di Perangkat A berhasil memulihkan seluruh profil, catatan, kredensial, field kustom, dan lampiran foto/PDF di Perangkat B dalam mode pesawat (*Airplane Mode*).

### REQ-010 — Privacy Shield UI (Masking, Clipboard, Screenshot & Recent Apps)
- **Feature Name:** Perlindungan Privasi Layar & Papan Klip
- **Description:** Lapisan perlindungan UI untuk mencegah kebocoran visual, rekaman layar, riwayat papan klip, maupun pratinjau aplikasi terbaru (*Recent Apps*).
- **User Story:** US-09
- **Priority:** **P0 (Critical)**
- **Expected Behavior:**
  1. `WindowManager.LayoutParams.FLAG_SECURE` aktif secara default di seluruh aktivitas aplikasi (mencegah *screenshot*, *screen recording*, proyeksi layar tak aman, dan menyamarkan tampilan di *Recent Apps*).
  2. Tambahan lapisan overlay gelap `#070B12` saat `ON_PAUSE` untuk memastikan perangkat OEM yang mengabaikan `FLAG_SECURE` di *Recent Apps* tetap tidak menampilkan konten brankas.
  3. Penyalinan field sensitif ke `ClipboardManager` menandai `ClipDescription.EXTRA_IS_SENSITIVE = true` (menyembunyikan pratinjau teks mengambang di Android 13+) dan menjadwalkan pembersihan otomatis papan klip setelah **30 detik** (dapat dikonfigurasi: 15 / 30 / 60 detik).
- **Validation Rules:** Setiap field diklasifikasikan ke dalam *Tier Sensitivitas* (`Public/Label`, `Sensitive`, `Highly Critical`) yang menentukan apakah boleh langsung disalin atau wajib *re-auth* terlebih dahulu.
- **Error Conditions:** Jika aplikasi dimatikan OS sebelum 30 detik berlalu, `WorkManager` / `Alarm` ringan atau pemeriksaan saat *resume* berikutnya membersihkan *clip* milik aplikasi bila masih tertinggal.
- **Security Considerations:** Jangan pernah menyertakan nilai kredensial atau judul catatan di dalam notifikasi sistem Android mana pun.
- **Acceptance Criteria:**
  - [ ] Tombol kombinasi *Power + Volume Down* untuk *screenshot* diblokir oleh OS pada seluruh layar kredensial dan *recovery phrase*.
  - [ ] Menyalin password di Android 13+ menampilkan pratinjau tertutup (`••••••`) pada *clipboard overlay* sistem dan terhapus otomatis setelah 30 detik.

---

## 12. Family Profile System

### 12.1 Evaluasi Model Arsitektur Profil Keluarga
Untuk aplikasi pribadi yang berjalan 100% lokal di satu perangkat, dievaluasi dua model:

| Aspek | Opsi A: Satu Pemilik Perangkat, Multi-Profil Terisolasi + Opsional Kunci Profil (**DIREKOMENDASIKAN**) | Opsi B: Multi-Akun Independen (Tiap Anggota Punya PIN & 12 Kata Sendiri) |
|---|---|---|
| **Autentikasi Utama** | 1 PIN Utama + Biometrik pemilik perangkat membuka brankas keluarga | Setiap profil mewajibkan login PIN berbeda |
| **Recovery Phrase** | **1 set 12 kata utama** memulihkan seluruh brankas keluarga | Pengguna harus mencatat & menyimpan 4–6 kertas 12 kata berbeda |
| **Backup & Restore** | **1 berkas `.pvault`** mencadangkan seluruh data keluarga sekaligus | Harus melakukan ekspor satu per satu untuk tiap anggota keluarga |
| **Kemudahan Pengelolaan** | Sangat cepat berpindah profil (*Saya ↔ Ayah ↔ Ibu*) dalam 1 ketukan | Friksi tinggi untuk kepala keluarga yang merawat data orang tua/anak |
| **Risiko Kehilangan Data** | Rendah (hanya 1 *Recovery Phrase* yang wajib dijaga ketat) | Sangat tinggi (risiko tertukar atau hilangnya *phrase* salah satu anggota) |
| **Proteksi Saat Ponsel Dipinjam** | Didukung melalui fitur opsional **"Kunci Profil (Re-auth Saat Buka)"** pada profil tertentu (mis. mengunci profil *"Saya"* saat menunjukkan data di profil *"Ayah"*) | Terpisah penuh sejak layar awal |

> **Keputusan Rekomendasi Arsitektur:** Gunakan **Opsi A** sebagai fondasi produk. Seluruh profil dikelola oleh satu pemilik perangkat di bawah satu enkripsi brankas utama dan satu 12-word *Recovery Phrase*, dilengkapi opsi toggle **"Wajibkan Verifikasi PIN/Biometrik Saat Membuka Profil Ini"** untuk skenario berbagi layar sementara.

### 12.2 Spesifikasi Pengelolaan Profil
1. **Atribut Profil:**
   - `id` (UUID v4)
   - `name` (contoh: *"Saya"*, *"Ayah"*, *"Ibu"*, *"Adik"*)
   - `relationship_label` (opsional: *Pribadi, Orang Tua, Pasangan, Anak, Saudara, Lainnya*)
   - `avatar_type` (`monogram` | `preset_icon` | `encrypted_photo`)
   - `accent_tint_index` (indeks token palet monokrom/steel-blue yang selaras dengan `design.md`, bukan warna pelangi mencolok)
   - `is_primary` (`Boolean`, profil default saat pertama kali masuk)
   - `require_reauth_on_switch` (`Boolean`, default `false`)
   - `sort_order` (`Int`)
2. **Pemilihan & Indikator Profil Aktif:**
   - Pada layar **Home**, seluruh profil ditampilkan sebagai kartu fitur (`card.feature` 2 kolom) yang memperlihatkan nama profil, ikon/avatar 40 dp, lencana **"Aktif"** pada profil terpilih, serta ringkasan jumlah item (*mis. "12 Kredensial · 5 Catatan"*).
   - Pada layar **Notes** dan **Credentials**, terdapat *Profile Context Pill* di bagian atas sehingga pengguna selalu sadar sedang melihat ruang milik siapa (mis. `[Avatar] Data Milik: Ayah ▾`) dan dapat berpindah profil lewat *Bottom Sheet* tanpa harus kembali ke Home.
3. **Perlindungan Penghapusan Tidak Disengaja:**
   - Profil berstatus `is_primary = true` tidak dapat dihapus sebelum pengguna menetapkan profil lain sebagai profil utama.
   - Penghapusan profil yang memiliki catatan atau kredensial mewajibkan 3 gerbang: (1) Dialog peringatan destruktif merah yang merinci jumlah persis catatan, kredensial, dan lampiran yang akan musnah; (2) Re-autentikasi Biometrik/PIN; (3) Input konfirmasi mengetik nama profil secara tepat.

---

## 13. Personal Notes

Setiap profil keluarga memiliki ruang **Catatan Pribadi** mandiri untuk menyimpan informasi naratif maupun daftar penting yang tidak terikat pada kaku-nya kolom kredensial (mis. riwayat alergi obat Ibu, detail nomor sertifikat tanah keluarga, instruksi darurat rumah, catatan wasiat/asuransi).

### 13.1 Fitur & Struktur Catatan
- **Judul Catatan:** Teks satu baris (maks. 120 karakter).
- **Isi Catatan:** Teks multi-baris berkapasitas besar (mendukung pemformatan ringan daftar poin/paragraf bersih, font `Inter` `body.large` 16 sp untuk keterbacaan optimal, serta blok monospace `JetBrains Mono` untuk kode/angka).
- **Kategori Catatan:** Bawaan per brankas (*Umum, Keluarga, Kesehatan & Medis, Properti & Aset, Pekerjaan, Darurat*) + pengguna dapat menambah kategori catatan sendiri.
- **Tag:** Label bebas multi-pilih (mis. `#penting`, `#pajak`, `#2026`).
- **Atribut Kontrol & Privasi:**
  - `is_favorite`: Menandai catatan agar muncul di daftar Pintasan Favorit profil.
  - `is_pinned`: Menyematkan catatan di urutan paling atas daftar.
  - `sensitivity_level`: `STANDARD` (cuplikan 2 baris tampil di daftar) atau `CONFIDENTIAL` (cuplikan isi disembunyikan di daftar dan meminta re-autentikasi PIN/Biometrik saat dibuka).
  - Lampiran dokumen/foto terenkripsi (opsional, maks. 5 file per catatan).
  - Metadata waktu otomatis: `created_at` dan `updated_at` (ditampilkan dalam format lokal Bahasa Indonesia, mis. *"Diperbarui 30 Nov 2026, 16:45"*).
- **Pencarian & Pengurutan:**
  - Pencarian *real-time* (debounce 250 ms) mencocokkan judul, isi catatan non-konfidensial, kategori, dan tag di dalam profil aktif.
  - Pengurutan: *Terbaru Diperbarui* (default), *Terbaru Dibuat*, *Judul A–Z*.

---

## 14. Credential & Sensitive Information Vault

PAPIC Vault menyediakan **6 kategori terstruktur** dengan form input, keyboard (`KeyboardType`), aturan pemformatan tampilan (*masking*), dan tingkat sensitivitas per-field yang dirancang khusus—bukan satu form generik untuk semua data.

### 14.1 Klasifikasi Tingkat Sensitivitas Field
| Tier | Kode | Perilaku di Layar Detail | Perilaku Salin (Copy) | Contoh Field |
|---|---|---|---|---|
| **Tier 3** | `STANDARD` | Tampil langsung | Langsung salin + toast | Nama Bank, Username, Email, URL, Alamat Rumah |
| **Tier 2** | `MASKED` | Tertutup sebagian/penuh (`•••• 4821` / `••••••••`), klik ikon mata untuk lihat | Langsung salin + flag sensitif + auto-clear 30 dtk | Nomor Rekening, NIK, No. KK, No. Paspor, Password Akun |
| **Tier 1** | `CRITICAL` | Tertutup penuh, **wajib Re-Auth (Biometrik/PIN)** untuk melihat (otomatis tertutup kembali setelah 30 dtk) | **Wajib Re-Auth** sebelum salin + auto-clear 15–30 dtk | Seed Phrase Kripto, Private Key, CVV Kartu, PIN ATM/M-Banking, Kode Pemulihan 2FA |

### 14.2 Spesifikasi Struktur Field per Kategori

#### Kategori 1: Personal Identity (`IDENTITY`)
Dirancang untuk dokumen kependudukan dan identitas resmi Indonesia maupun internasional:
- **Sub-tipe Dokumen (Selector):** *KTP / Identitas Utama*, *Kartu Keluarga (KK)*, *Paspor*, *SIM (A/C/B)*, *NPWP*, *BPJS / Asuransi Kesehatan*, *Akta / Dokumen Resmi Lainnya*.
- **Field Terstruktur:**
  - `title` *(Wajib, Tier 3)* — Contoh: *"KTP Ayah"*, *"Paspor Nadia"*
  - `full_name` *(Tier 3)* — Nama lengkap sesuai dokumen
  - `nik` *(Numerik 16 digit, Tier 2 Masked `3273 •••• •••• 0001`)* — Nomor Induk Kependudukan
  - `kk_number` *(Numerik 16 digit, Tier 2 Masked)* — Nomor Kartu Keluarga
  - `document_number` *(Monospace, Tier 2 Masked)* — Nomor Paspor / Nomor SIM / Nomor NPWP / Nomor Polis
  - `birth_place_date` *(Tier 3)* — Tempat & Tanggal Lahir
  - `blood_type_gender` *(Tier 3)* — Jenis Kelamin & Golongan Darah
  - `address_on_id` *(Multi-baris, Tier 3)* — Alamat sesuai identitas
  - `issued_by` & `issue_date` *(Tanggal, Tier 3)* — Instansi & Tanggal Terbit
  - `expiry_date` *(Tanggal, Tier 3 + indikator Warning jika H-90 masa berlaku habis)* — Masa Berlaku (Paspor/SIM)
  - `notes` *(Multi-baris, Tier 3)* & `attachments` *(Scan foto depan/belakang terenkripsi)*

#### Kategori 2: Banking & Financial (`FINANCIAL`)
Dirancang untuk rekening bank, kartu debit/kredit, *e-wallet*, dan instrumen finansial:
- **Sub-tipe:** *Rekening & Kartu Debit*, *Kartu Kredit*, *E-Wallet / Bank Digital*, *Investasi / Sekuritas (RDN/SBN)*.
- **Field Terstruktur:**
  - `title` *(Wajib, Tier 3)* — Contoh: *"BCA Tahapan Utama"*, *"Kartu Kredit Mandiri Visa"*
  - `institution_name` *(Tier 3, dengan saran offline bank populer Indonesia)* — Nama Bank / Institusi
  - `account_holder` *(Tier 3)* — Nama Pemilik Rekening / Kartu
  - `account_number` *(Numerik Monospace, Tier 2)* — Nomor Rekening / Nomor VA / SID
  - `card_number` *(Numerik 15–19 digit dengan spasi grup 4 digit, Tier 2 Masked `•••• •••• •••• 8821`)* — Nomor Kartu Debit / Kredit
  - `card_expiry` *(Format `MM/YY`, Tier 2)* — Masa Berlaku Kartu
  - `card_cvv` *(Numerik 3–4 digit, **Tier 1 Critical**)* — CVV / CVC
  - `atm_or_tx_pin` *(Numerik, **Tier 1 Critical**)* — PIN Kartu / PIN Transaksi M-Banking
  - `ibanking_user_id` *(Tier 2)* — User ID Mobile/Internet Banking
  - `ibanking_password` *(**Tier 1 Critical**)* — Password Login Banking
  - `branch_swift_code` *(Tier 3)* — Cabang / Kode Bank / SWIFT
  - `customer_service_notes` *(Multi-baris, Tier 3)* — Catatan tambahan / limit kartu

#### Kategori 3: Account & Login (`LOGIN`)
Dirancang untuk akun email, media sosial, layanan digital, dan portal kerja:
- **Field Terstruktur:**
  - `title` *(Wajib, Tier 3)* — Nama Layanan / Aplikasi (contoh: *"Gmail Pribadi"*, *"GitHub"*)
  - `website_or_app` *(URL/Nama Paket, Tier 3)* — Website atau nama aplikasi
  - `email` *(Keyboard Email, Tier 3)* — Alamat Email Terdaftar
  - `username` *(Monospace, Tier 3)* — Username / ID Login / Nomor HP Terdaftar
  - `password` *(Monospace + Generator + Indikator Kekuatan, **Tier 2 Masked**)* — Kata Sandi
  - `totp_or_2fa_info` *(Monospace, **Tier 1 Critical**)* — Kunci Setup 2FA / Metode Autentikasi Dua Faktor
  - `recovery_codes` *(Multi-baris Monospace, **Tier 1 Critical**)* — Backup / Recovery Codes Akun & Email/HP Pemulihan
  - `security_questions` *(Multi-baris, Tier 2)* — Pertanyaan & Jawaban Keamanan Akun
  - `notes` *(Multi-baris, Tier 3)*

#### Kategori 4: Crypto & Digital Wallet (`CRYPTO`)
Dirancang khusus untuk *non-custodial wallet* maupun akun *crypto exchange*:
- **Sub-tipe:** *Self-Custody Wallet (Seed/PK)*, *Hardware Wallet Reference*, *Crypto Exchange Account*.
- **Field Terstruktur:**
  - `title` *(Wajib, Tier 3)* — Nama Wallet / Akun (contoh: *"Ledger Utama"*, *"Phantom Solana"*, *"Indodax"*)
  - `network` *(Selector Offline: Bitcoin, Ethereum, Solana, Arbitrum, Base, Optimism, Polygon, BSC, Avalanche, Tron, Multi-Chain, Custom)* — Jenis Jaringan
  - `wallet_address` *(Monospace, Tier 3 dengan pemenggalan tengah opsional & tombol salin penuh)* — Public Wallet Address
  - `seed_phrase` *(Grid/Multi-baris 12/18/24 kata Monospace, **Tier 1 Critical**)* — Seed / Secret Recovery Phrase Wallet
  - `bip39_passphrase` *(Monospace, **Tier 1 Critical**)* — Optional 25th Word / Passphrase
  - `private_key` *(Monospace, **Tier 1 Critical**)* — Private Key (`0x...` / WIF / Base58)
  - `derivation_path` *(Monospace, Tier 3)* — Contoh: `m/44'/60'/0'/0/0`
  - `exchange_info` *(Email/UID/Password/API Secret/Withdrawal PIN untuk Exchange, **Tier 1/2**)*
  - `notes` *(Multi-baris, Tier 3)*

#### Kategori 5: Personal Information (`PERSONAL_INFO`)
Dirancang untuk informasi kontak, alamat, keluarga, kesehatan, dan referensi pribadi non-login:
- **Field Terstruktur:**
  - `title` *(Wajib, Tier 3)* — Contoh: *"Alamat & Kontak Utama Ibu"*, *"Data Medis & Asuransi Adik"*
  - `phone_primary` & `phone_secondary` *(Keyboard Telepon, Tier 3)* — Nomor Telepon Utama & Cadangan
  - `email_personal` *(Tier 3)* — Email Kontak
  - `full_address` *(Multi-baris, Tier 3)* — Alamat Lengkap, RT/RW, Kode Pos
  - `emergency_contact` *(Tier 3)* — Nama, Hubungan & Nomor Kontak Darurat
  - `family_or_medical_info` *(Multi-baris, Tier 2/3)* — Alergi, Riwayat Medis Penting, Ukuran, Silsilah/Informasi Keluarga
  - `important_dates` *(Daftar label + tanggal, Tier 3)* — Tanggal Lahir, Pernikahan, Jatuh Tempo Penting
  - `notes` *(Multi-baris, Tier 3)*

#### Kategori 6: Custom Secure Records (`CUSTOM`)
Memungkinkan pengguna membuat struktur penyimpanan untuk kebutuhan unik apa pun (mis. *Sertifikat Rumah/SHM, BPKB Kendaraan, Lisensi Software, Kombinasi Brankas Fisik, Kode Wi-Fi Rumah*):
- **Pembuatan Template Kategori Kustom:** Pengguna dapat membuat nama kategori baru (mis. *"Dokumen Kendaraan"*) dan memilih ikon dari pustaka ikon outline internal.
- **Definisi Field Dinamis per Record / Template:**
  - `field_label` (contoh: *"Nomor Rangka"*, *"Kode Kombinasi Brankas"*)
  - `field_type`:
    1. `TEXT` (Teks biasa satu baris — Tier 3)
    2. `SECRET` (Teks rahasia tertutup `••••••` — Tier 2)
    3. `CRITICAL_SECRET` (Rahasia tingkat tinggi wajib Re-Auth — Tier 1)
    4. `MULTILINE` (Teks panjang multi-baris)
    5. `NUMBER` (Angka / Nominal tabular `tnum`)
    6. `DATE` (Pemilih Tanggal)
    7. `URL` (Tautan referensi, tanpa auto-preview internet)
  - Urutan field dapat diatur naik/turun (`sort_order`), ditambah, atau dihapus kapan saja.

---

## 15. Authentication & Security

### 15.1 Perbedaan Peran PIN/Biometrik vs Kunci Enkripsi Data
Penting bagi arsitektur keamanan PAPIC Vault bahwa **PIN 6-digit BUKAN kunci yang mengenkripsi langsung ribuan baris data di database**:
1. Seluruh data dienkripsi menggunakan **Data Encryption Key (`DEK`)** 256-bit yang dibangkitkan secara acak murni (`SecureRandom`).
2. **PIN** dan **Biometrik** berfungsi sebagai **mekanisme pembuka kunci lokal (*Key-Wrapping Authenticators*)** yang mendekripsi salinan terbungkus dari `DEK` ke dalam memori volatil (RAM) saat sesi aktif.
3. Keuntungan arsitektural:
   - Mengganti PIN atau mereset biometrik berlangsung instan (< 300 ms) karena hanya membungkus ulang 32-byte `DEK`, tanpa mendekripsi dan mengenkripsi ulang seluruh database dan lampiran foto/PDF.
   - Kekuatan enkripsi data pada disk tetap penuh 256-bit entropi acak meskipun pengguna memakai PIN 6 digit untuk kenyamanan harian.

### 15.2 Pengikatan Perangkat Keras untuk PIN (*Hardware-Bound PIN Verification*)
Untuk mengatasi kelemahan ruang kunci 6 digit terhadap serangan *brute-force* offline:
- Saat setup PIN, kunci pembungkus `KEK_pin_sw` diturunkan dari `PIN + pin_salt (32 byte)` menggunakan **Argon2id** (`memory = 64 MiB`, `iterations = 3`, `parallelism = 2`).
- `DEK` dibungkus dengan `KEK_pin_sw` menghasilkan *ciphertext* lapis dalam, lalu *ciphertext* tersebut **dienkripsi lapis kedua menggunakan kunci rahasia AES-256-GCM di dalam Android Keystore (`TEE` / `StrongBox`)** yang bersifat non-ekspor (`exportable = false`).
- **Dampak Keamanan:** Penyerang yang berhasil menyalin berkas internal aplikasi dari ponsel ke komputer super **tidak dapat melakukan brute-force PIN secara offline**, karena lapisan luar `wrapped_dek_pin` membutuhkan chip perangkat keras fisik ponsel tersebut untuk didekripsi.

### 15.3 Siklus Penguncian & Re-Autentikasi
- **Auto-Lock Inaktivitas:** Timer direset pada setiap sentuhan layar (`dispatchTouchEvent`). Default **3 menit** (opsi: *1 menit, 3 menit, 5 menit, 10 menit*). Saat tersisa < 30 detik, tampilkan indikator hitung mundur halus yang dapat diperpanjang dengan satu ketukan.
- **Background & Screen-Off Lock:**
  - Layar ponsel mati (`ACTION_SCREEN_OFF`) → **Kunci Seketika (0 detik)**.
  - Aplikasi berpindah ke background (`ProcessLifecycleOwner` `ON_STOP`) → Kunci sesuai setelan *Background Grace Period* (default: **Segera / 0 detik**; dengan pengecualian aman otomatis selama maks. 60 detik khusus saat aplikasi sedang memanggil *System File Picker / SAF* untuk memilih lampiran atau menyimpan backup agar alur tidak terputus).
- **Tindakan Sensitif yang Mewajibkan Re-Authentication (Biometrik / PIN) Meskipun Brankas Sedang Terbuka:**
  1. Melihat atau menyalin field berlabel **Tier 1 (`CRITICAL`)** seperti *Seed Phrase*, *Private Key*, *CVV*, atau *PIN Bank* (berlaku jendela otorisasi singkat 60 detik per aksi/item agar tidak mengganggu bila menyalin 2 field berurutan, atau selalu minta ulang sesuai pengaturan).
  2. Membuat berkas **Backup Terenkripsi (`.pvault`)**.
  3. Mengganti **PIN** atau merotasi **12-Word Recovery Phrase**.
  4. Menghapus **Profil Keluarga** yang berisi data atau menjalankan **Reset Total Brankas**.
  5. Menonaktifkan fitur keamanan kritis (mis. mematikan `FLAG_SECURE` jika opsi diizinkan).

---

## 16. Recovery Phrase System (12 Words)

### 16.1 Hubungan Teknis: Entropy → BIP39 Mnemonic → Key Derivation → Enkripsi
> **Prinsip Kriptografi Jujur:** Standar **BIP39 BUKAN algoritma enkripsi**. BIP39 semata-mata adalah standar pengodean entropi biner menjadi kata-kata manusiawi beserta *checksum* pendeteksi salah ketik. Keamanan kerahasiaan dan integritas data pada PAPIC Vault disediakan oleh fungsi derivasi kunci tahan-serangan (**Argon2id** & **HKDF-SHA256**) serta enkripsi terautentikasi (**AES-256-GCM**).

Alur matematis dan kriptografis secara presisi:
1. **Sumber Entropy (CSPRNG):**
   - Menggunakan `java.security.SecureRandom` (didukung PRNG kernel Linux `/dev/urandom` & *hardware RNG* perangkat Android) untuk menghasilkan tepat **16 byte (128 bit)** entropi acak murni $E$.
2. **Pembentukan Checksum & 12 Kata (BIP39 Standard):**
   - Hitung hash `SHA-256(E)`. Ambil **4 bit pertama** ($\frac{128}{32} = 4\text{ bit}$) sebagai *checksum* $CS$.
   - Gabungkan $E \parallel CS$ menghasilkan deretan **132 bit**.
   - Bagi 132 bit menjadi **12 segmen masing-masing 11 bit** ($12 \times 11 = 132$). Setiap nilai 11-bit ($0\text{–}2047$) memetakan tepat 1 kata pada kamus standar BIP39 English (`2.048` kata).
3. **Derivasi Kunci Pemulihan (`RKEK` — Recovery Key Encryption Key):**
   - Normalisasi 12 kata: huruf kecil (*lowercase*), pemangkasan spasi berlebih, digabung dengan satu spasi ASCII (`" "`), dikodekan sebagai UTF-8 NFKD.
   - Bangkitkan **Salt Root Pemulihan (`S_recovery`)** sepanjang **32 byte (256 bit)** menggunakan `SecureRandom`.
   - Turunkan `RKEK` (32 byte / 256 bit) menggunakan **Argon2id**:
     $$\text{RKEK} = \text{Argon2id}(\text{password} = \text{Mnemonic}_{\text{NFKD}}, \text{salt} = S_{\text{recovery}}, m = 65536\text{ KiB}, t = 3, p = 2, \text{len} = 32)$$
   - *(Catatan Teknis)*: Meskipun 12 kata BIP39 sudah memiliki entropi murni 128-bit ($2^{128} \approx 3.4 \times 10^{38}$ kemungkinan, mustahil di-*brute-force* penuh), penggunaan Argon2id 64 MiB memberikan perlindungan berlapis tambahan apabila pengguna kelak kehilangan/lupa 1 kata di kertasnya dan penyerang mencoba menebak kombinasi kata yang hilang pada file backup yang bocor.
4. **Pembungkusan `DEK` pada Slot Recovery:**
   - Bungkus `DEK` menggunakan **AES-256-GCM** dengan kunci `RKEK`, *nonce/IV* acak **12 byte (96 bit)**, *authentication tag* **128 bit**, dan `AAD = "PAPIC-RECOVERY-SLOT-V1" || vault_uuid`.
   - Simpan hanya `{ S_recovery, iv_recovery, wrapped_dek_recovery }` di header metadata. **Hapus 12 kata dan `RKEK` dari memori seketika.**

### 16.2 Alur Penampilan, Verifikasi, Penggantian, dan Kehilangan Phrase
1. **Saat Pertama Kali Dibuat:**
   - Ditampilkan dalam grid 2 kolom × 6 baris bernomor `01`–`12` dengan font `JetBrains Mono`.
   - Secara default tertutup kabut (*blur/masked*); pengguna menekan tombol *"Tahan atau Ketuk untuk Menampilkan"* setelah memastikan tidak ada kamera/orang lain di sekitar.
   - **Pencegahan Kebocoran:** `FLAG_SECURE` wajib aktif (anti-*screenshot* & *screen-record*), **tidak ada tombol Copy ke Clipboard**, tidak ada tombol Bagikan/Simpan Gambar, input keyboard memakai mode privat (`IME_FLAG_NO_PERSONALIZED_LEARNING`), dan dilarang keras mencetak variabel kata ke `Logcat`.
2. **Verifikasi Kepemilikan Phrase:**
   - Pengguna wajib melewati layar verifikasi di mana sistem mengacak permintaan **4 posisi nomor urut** (mis. *"Pilih/ketik kata ke-03, ke-06, ke-09, dan ke-12"*).
   - Hanya jika keempat posisi dijawab 100% tepat secara berurutan, brankas diaktifkan.
3. **Penggantian (Rotasi) Recovery Phrase:**
   - Jika pengguna menduga kertas catatannya terlihat orang lain, melalui *Security Settings > Ganti Recovery Phrase*:
   - Wajib verifikasi PIN/Biometrik → sistem membuat 12 kata baru + `S_recovery` baru → membungkus ulang `DEK` yang sedang aktif ke `wrapped_dek_recovery` baru → mewajibkan kuis verifikasi 4 kata → menampilkan peringatan tegas bahwa **pengguna wajib segera membuat file Backup `.pvault` baru** karena backup baru hanya dapat dibuka dengan 12 kata yang baru.
4. **Konsekuensi Jika Recovery Phrase Hilang:**
   - **Kasus 1 — Phrase hilang, TETAPI pengguna masih ingat PIN / Biometrik aktif di ponsel yang masih berfungsi:** Data **TIDAK hilang**. Pengguna cukup masuk ke aplikasi menggunakan PIN/Biometrik, membuat **Recovery Phrase 12 kata yang baru** (merotasi *Slot Recovery*), lalu membuat file Backup `.pvault` baru.
   - **Kasus 2 — Phrase hilang, DAN ponsel hilang/rusak ATAU pengguna lupa PIN sekaligus biometrik terkunci:** Secara matematis dan kriptografis, **data di dalam brankas maupun di dalam file backup `.pvault` TIDAK DAPAT DIPULIHKAN oleh siapa pun**, termasuk pembuat aplikasi PAPIC Vault. Tidak ada *backdoor*, tidak ada server reset password, dan aplikasi wajib menjelaskan konsekuensi ini secara transparan sejak awal.

---

## 17. Offline Architecture

### 17.1 Penghapusan Total Ketergantungan Cloud & Supabase
PAPIC Vault v1.0 memutus 100% ketergantungan arsitektur sebelumnya terhadap Supabase:
- **Dihapus:** Supabase Auth (Email/OTP/OAuth), Supabase PostgreSQL & RLS jarak jauh, Supabase Storage, serta seluruh pemanggilan jaringan eksternal (Google Fonts CDN, Google S2 Favicon API).
- **Kebijakan Izin Android (`AndroidManifest.xml`):**
  - **TIDAK meminta `android.permission.INTERNET`** maupun `ACCESS_NETWORK_STATE`.
  - Menambahkan deklarasi eksplisit:
    `<uses-permission android:name="android.permission.INTERNET" tools:node="remove" />`
    untuk menjamin bahkan pustaka pihak ketiga tidak dapat menyelipkan izin internet saat proses *manifest merger* Gradle.
  - Izin yang digunakan hanya izin lokal minimal yang relevan:
    - `USE_BIOMETRIC` (untuk `BiometricPrompt` lokal).
    - Pemilih berkas lampiran dan penyimpanan cadangan menggunakan **Android Photo Picker** & **Storage Access Framework (SAF)** berbasis `Intent` sehingga **tidak memerlukan izin penyimpanan luas** (`READ_EXTERNAL_STORAGE` / `MANAGE_EXTERNAL_STORAGE`).

### 17.2 Diagram Arsitektur Lapisan Aplikasi (Clean Architecture + MVVM/MVI)

```mermaid
flowchart TD
    subgraph UI["Presentation Layer (Jetpack Compose + :designsystem)"]
        S1["Onboarding & Auth Screens"]
        S2["Home & Family Profile Switcher"]
        S3["Notes & 6-Category Vault Screens"]
        S4["Backup, Restore & Security Settings"]
    end

    subgraph Domain["Domain Layer (Pure Kotlin UseCases)"]
        U1["VaultSessionManager (Auto-Lock & Re-Auth)"]
        U2["FamilyProfile & VaultCrudUseCases"]
        U3["CryptoKeyHierarchy & Bip39Engine"]
        U4["AtomicBackupRestoreUseCase"]
    end

    subgraph Data["Local Data & Security Layer (100% Offline)"]
        D1[("Room + SQLCipher (AES-256 DB)")]
        D2[("Encrypted Blob Store (Tink StreamingAead)")]
        D3[("Proto DataStore (Vault Header & Lockout State)")]
        D4[["Android Keystore (TEE / StrongBox)"]]
    end

    UI --> Domain
    Domain --> D1
    Domain --> D2
    Domain --> D3
    U3 --> D4
    U1 --> D4
```

---

## 18. Local Data Storage

### 18.1 Evaluasi Penyimpanan Lokal & Pemilihan Teknologi
1. **Basis Data Terstruktur: `Room` + `SQLCipher for Android` (`net.zetetic:sqlcipher-android` 4.x):**
   - Mengenkripsi seluruh halaman (*page-level AES-256*) berkas SQLite beserta indeks pencarian dan *Write-Ahead Log (WAL)*.
   - Memungkinkan pencarian teks cepat (`FTS4` / indeks kolom) atas judul, tag, dan isi catatan milik sebuah profil keluarga saat brankas terbuka tanpa harus mendekripsi ribuan baris satu per satu di loop aplikasi, sekaligus memastikan 0% metadata bocor saat aplikasi terkunci.
2. **Metadata Header Brankas & Status Lockout: `Jetpack Proto DataStore`:**
   - Menyimpan header kriptografi publik/terbungkus yang dibutuhkan *sebelum* database dibuka: `vault_uuid`, versi skema, status onboarding, *Slot PIN* (`pin_salt`, `wrapped_dek_pin` yang terikat Keystore), *Slot Biometrik* (`wrapped_dek_bio`), *Slot Recovery* (`recovery_salt`, `wrapped_dek_recovery`), serta penghitung kegagalan PIN & waktu *cooldown* yang diautentikasi HMAC/GCM.
3. **Penyimpanan Lampiran Dokumen/Foto: `Encrypted Internal File Store`:**
   - Disimpan di `context.filesDir/vault_blobs/<blob_uuid>.bin` (direktori privat sandbox aplikasi yang dilindungi kernel Linux UID + File-Based Encryption Android).
   - Setiap berkas dienkripsi per-potongan 4 KB menggunakan **Google Tink `StreamingAead` (`AES256_GCM_HKDF_4KB`)** dengan kunci turunan `HKDF(DEK, blob_uuid)`, sehingga membuka PDF 10 MB tidak memakan puncak memori RAM berlebih.
   - `android:allowBackup="false"` dan `android:fullBackupContent` disetel menolak pencadangan otomatis Android Auto Backup ke Google Drive agar berkas internal dan status *cooldown* tidak disinkronkan diam-diam oleh OS.
4. **Migrasi Skema & Integritas Atomik:**
   - Room `Migration` terversi ketat dengan ekspor skema JSON (`room.schemaLocation`) yang diuji otomatis pada CI/unit test.
   - Seluruh operasi multi-tabel (mis. simpan kredensial + field dinamis + relasi tag + metadata lampiran, atau hapus profil beserta isinya) dibungkus dalam `@Transaction` Room; penghapusan lampiran fisik disinkronkan melalui mekanisme *commit-safe cleanup* agar tidak meninggalkan *orphan files*.

---

## 19. Encryption Architecture

### 19.1 Hierarki Kunci Berlapis (*3-Slot Key Wrapping + Subkey Derivation*)

```mermaid
flowchart TD
    DEK["Vault Master Key (DEK)\n256-bit Random (SecureRandom)"]

    subgraph Slots["3 Key-Wrapping Slots (Stored in Proto DataStore Header)"]
        S_PIN["Slot A: PIN Unlock\nArgon2id(PIN, S_pin) +\nAndroid Keystore AES-256-GCM (TEE/StrongBox)"]
        S_BIO["Slot B: Biometric Unlock\nAndroid Keystore AES-256-GCM\n(BiometricPrompt CryptoObject, Class 3)"]
        S_REC["Slot C: Recovery & Backup\nArgon2id(12-Word BIP39, S_recovery)\nAES-256-GCM + 128-bit Tag"]
    end

    subgraph Subkeys["Domain-Separated Subkeys via HKDF-SHA256(DEK, info)"]
        K_DB["K_sqlcipher\ninfo = 'PAPIC-SQLCIPHER-DB-V1'\nEncrypts Full Room Database"]
        K_FLD["K_field_aead\ninfo = 'PAPIC-FIELD-AEAD-V1'\nPer-Field AES-256-GCM for Tier-1/2 Secrets"]
        K_BLB["K_blob_stream\ninfo = 'PAPIC-BLOB-STREAM-V1' || blob_id\nTink StreamingAead (4KB Chunks)"]
        K_BKP["K_backup_file\ninfo = 'PAPIC-BACKUP-ARCHIVE-V1' || backup_nonce\nEncrypts .pvault Archive"]
    end

    S_PIN -->|Unwraps into RAM| DEK
    S_BIO -->|Unwraps into RAM| DEK
    S_REC -->|Unwraps on Recovery/Restore| DEK

    DEK --> K_DB
    DEK --> K_FLD
    DEK --> K_BLB
    DEK --> K_BKP
```

### 19.2 Spesifikasi Primitif & Parameter Kriptografi
| Komponen | Standar / Algoritma | Parameter & Ukuran | Library Teruji |
|---|---|---|---|
| **CSPRNG** | OS Kernel + Hardware RNG | 128-bit (BIP39), 256-bit (DEK & Salt), 96-bit (GCM Nonce) | `java.security.SecureRandom` |
| **Mnemonic Encoding** | **BIP39** | 128-bit entropy + 4-bit SHA-256 checksum = 12 kata | Modul Kotlin BIP39 teruji vektor resmi |
| **Password/PIN/Phrase KDF** | **Argon2id** (RFC 9106) | `m = 65536 KiB` (64 MiB), `t = 3`, `p = 2`, `salt = 32 B`, `out = 32 B` | `bouncy-castle` / `lazysodium` / `argon2kt` |
| **Subkey Expansion** | **HKDF-SHA256** (RFC 5869) | `IKM = DEK (32 B)`, `salt = 32 B`, domain-specific `info` | Google Tink / `javax.crypto` |
| **Symmetric AEAD** | **AES-256-GCM** (NIST SP 800-38D) | Kunci 256-bit, Nonce/IV acak unik 12-byte (96-bit), Auth Tag 128-bit | Google Tink (`Aead`) / `AndroidKeyStore` |
| **Large File Encryption** | **AES256-GCM-HKDF-4KB** | Potongan *stream* 4 KB terautentikasi (anti-*reorder* & anti-*truncation*) | Google Tink (`StreamingAead`) |
| **Database Encryption** | **SQLCipher 4.x** | AES-256 page encryption, HMAC-SHA512 per page, `kdf_iter = 1` (karena kunci disuplai langsung dari `K_sqlcipher` berentropi penuh 256-bit) | `net.zetetic:sqlcipher-android` |

### 19.3 Pengikatan Konteks (*Associated Authenticated Data — AAD*) & Higiene Memori
1. **Pencegahan Manipulasi Silang (*Cut-and-Paste Ciphertext Attack*):** Setiap enkripsi field rahasia Tier-1/Tier-2 menyertakan `AAD = version || profile_id || record_id || field_key`. Menyalin *ciphertext* password dari satu baris database ke baris lain akan langsung gagal didekripsi karena ketidakcocokan `AAD`.
2. **Higiene Memori Volatil:**
   - Kunci `DEK`, `RKEK`, dan PIN direpresentasikan sebagai `ByteArray` / `CharArray` (bukan `String` *immutable* sejauh dimungkinkan pada lapisan kriptografi) dan dipanggil `.fill(0)` segera setelah `lockVault()` atau selesai menurunkan kunci.
   - Daftar item di layar hanya memuat metadata tampilan dan mask; nilai rahasia `CRITICAL` didekripsi *just-in-time* saat diminta dan dibersihkan saat keluar dari layar detail (`DisposableEffect` Compose).

### 19.4 Pembagian Tanggung Jawab Keamanan
| Lapisan | Tanggung Jawab Keamanan |
|---|---|
| **OS Android & Hardware (TEE / StrongBox)** | Isolasi proses UID Linux, File-Based Encryption (FBE) perangkat, penyimpanan kunci non-ekspor Android Keystore, pencocokan sensor sidik jari/wajah di *TrustZone*, penegakan `FLAG_SECURE`, dan blokir akses internet level kernel (tanpa izin `INTERNET`). |
| **Mesin Kriptografi Aplikasi PAPIC Vault** | Pembangkitan entropi `DEK` & BIP39, derivasi Argon2id/HKDF, enkripsi ganda SQLCipher + per-field AES-256-GCM dengan AAD, enkripsi berkas `.pvault`, *rate-limiting* monotonik, *auto-lock*, dan pembersihan *clipboard*. |
| **Pemilik Produk / Pengguna** | Menjaga kerahasiaan PIN perangkat, mencatat 12 kata *Recovery Phrase* secara fisik di media offline yang aman, membuat berkas cadangan `.pvault` secara berkala ke media eksternal, dan menyimpan salinan fisik dokumen vital negara. |

---

## 20. Backup & Restore

### 20.1 Cakupan Data Backup Lengkap
Satu berkas cadangan `.pvault` mengemas secara utuh:
1. Seluruh **Profil Keluarga** beserta atribut avatar/pengaturannya.
2. Seluruh **Catatan Pribadi** per profil beserta status favorit/pin/tingkat kerahasiaannya.
3. Seluruh **Kredensial & Informasi Sensitif** dari keenam kategori beserta definisi **Kategori & Field Kustom**.
4. Seluruh **Kategori, Folder/Grup, dan Tag** beserta relasinya.
5. Seluruh **Lampiran Dokumen/Foto** terenkripsi (opsional toggle *"Sertakan Lampiran Media"* yang aktif secara default, dengan indikator estimasi ukuran berkas sebelum ekspor).

### 20.2 Spesifikasi Format Berkas Cadangan (`.pvault` v1 Envelope)
Berkas cadangan menggunakan struktur biner terautentikasi agar efisien untuk lampiran dan tahan korupsi data:

```text
+-----------------------------------------------------------------------+
| 1. MAGIC BYTES (4 Bytes) : ASCII "PVLT"                               |
| 2. FORMAT VERSION (2 Bytes, UInt16 BE) : 0x0001                       |
| 3. HEADER LENGTH (4 Bytes, UInt32 BE)                                 |
| 4. CLEARTEXT JSON HEADER (UTF-8, diikat penuh sebagai AAD AEAD!) :    |
|    {                                                                  |
|      "schema_version": 1,                                             |
|      "app_version_code": 100,                                         |
|      "created_at_utc": "2026-11-30T10:00:00Z",                        |
|      "kdf": { "alg": "ARGON2ID", "m_kib": 65536, "t": 3, "p": 2 },    |
|      "recovery_salt_b64": "<32-byte salt>",                           |
|      "wrapped_dek_recovery_b64": "<AES-256-GCM wrapped DEK>",         |
|      "wrapped_dek_iv_b64": "<12-byte IV>",                            |
|      "backup_hkdf_nonce_b64": "<32-byte random nonce>",               |
|      "payload_cipher": "TINK_AES256_GCM_HKDF_4KB"                     |
|    }                                                                  |
| 5. ENCRYPTED PAYLOAD STREAM (AES256-GCM-HKDF-4KB, AAD = Bytes 1..4) : |
|    ZIP/TAR terkompresi di dalam ciphertext yang memuat:               |
|    ├── manifest.json (daftar file + hash SHA-256 tiap entitas & blob) |
|    ├── vault_data.json (profil, catatan, kredensial, field, tag)      |
|    └── blobs/<blob_uuid>.bin (berkas lampiran dokumen/foto)           |
+-----------------------------------------------------------------------+
```

**Mengapa desain envelope ini unggul:**
- Saat **Backup**, pengguna cukup verifikasi PIN/Biometrik (tidak perlu mengambil kertas 12 kata dari lemari besi hanya untuk membuat backup bulanan). Aplikasi memakai `DEK` di memori + `backup_hkdf_nonce` baru untuk menurunkan `K_backup_file` unik, dan menyertakan *Slot Recovery* (`recovery_salt` + `wrapped_dek_recovery`) ke dalam header terautentikasi.
- Saat **Restore** di ponsel baru, pengguna memasukkan **12 kata Recovery Phrase** → aplikasi menurunkan `RKEK` via Argon2id → membuka `DEK` dari `wrapped_dek_recovery` → menurunkan `K_backup_file` → mendekripsi dan memverifikasi setiap potongan 4 KB *stream* sekaligus memastikan tidak ada satu karakter pun pada header JSON yang dimodifikasi.

### 20.3 Penanganan 9 Kondisi Error & Edge Cases pada Backup/Restore

| # | Kondisi / Skenario | Penanganan Sistem & Pesan Pengguna |
|---|---|---|
| 1 | **Berkas backup rusak / terpotong** | Tag autentikasi GCM atau hash SHA-256 di `manifest.json` gagal pada tahap *staging*; transaksi dibatalkan 100%; pesan: *"Berkas cadangan rusak atau tidak lengkap. Data Anda saat ini tidak berubah."* |
| 2 | **12 kata Recovery Phrase salah** | Jika *checksum* BIP39 salah → ditolak instan dengan penanda salah ketik. Jika *checksum* valid tetapi `unwrapDEK` gagal → ditolak + jeda anti-*brute-force*; pesan: *"Recovery phrase tidak cocok dengan berkas cadangan ini."* |
| 3 | **Berkas tidak kompatibel (bukan `.pvault`)** | Pemeriksaan 4 byte pertama `PVLT` gagal sebelum alokasi memori besar; pesan: *"Berkas yang dipilih bukan format cadangan PAPIC Vault (.pvault)."* |
| 4 | **Versi backup lama vs versi lebih baru** | Backup versi lama (`schema_version < current`) otomatis dijalankan melalui *Backup Schema Upgrader*. Backup dari aplikasi masa depan (`schema_version > current`) ditolak rapi dengan anjuran memperbarui aplikasi PAPIC Vault. |
| 5 | **Backup kosong (0 profil / 0 item)** | Saat membuat backup kosong, tampilkan peringatan konfirmasi. Saat merestore backup valid namun kosong, tampilkan pratinjau *"0 Catatan, 0 Kredensial"* agar pengguna tidak menimpa data berisi tanpa sadar. |
| 6 | **Ruang penyimpanan tidak mencukupi** | Hitung `StatFs.availableBytes` sebelum mulai; jika kurang dari $2.2 \times$ ukuran berkas, tolak di awal dengan rincian jumlah MB ruang yang perlu dikosongkan. |
| 7 | **Restore ke perangkat baru (Fresh Install)** | Memulihkan seluruh profil & data ke database baru, mewarisi *Slot Recovery* dari cadangan, lalu wajib mengarahkan pengguna ke layar **Buat PIN Lokal Baru** & opsional aktivasi Biometrik perangkat baru tersebut. |
| 8 | **Restore ke aplikasi yang sudah memiliki data** | **Dilarang keras menimpa otomatis.** Tampilkan layar perbandingan (*Data di Perangkat Ini* vs *Isi Berkas Cadangan*) dengan 2 pilihan eksplisit: **(a) Gabungkan Data (Merge)**—menyatukan profil bernama/ber-ID sama dan melewati/membuat salinan aman bila ada konflik edit, atau **(b) Ganti Seluruhnya (Replace)**—menghapus brankas lama setelah re-auth + mengetik kata `GANTI`. |
| 9 | **Interupsi proses (baterai habis / USB tercabut)** | Ekstraksi dilakukan ke folder sementara `filesDir/restore_staging/` dan database sementara; penggantian ke database utama hanya terjadi setelah 100% verifikasi hash selesai. Sisa *staging* dibersihkan otomatis saat peluncuran aplikasi berikutnya. |

---

## 21. Privacy Disclaimer & First-Time Onboarding

### 21.1 Substansi Pernyataan Privasi & Keamanan (Transparan, Tanpa Menakut-nakuti)
Bahasa yang ditampilkan pada onboarding ditulis dengan nada tenang, jernih, menghormati kecerdasan pengguna, dan bebas jargon hukum yang berbelit:
1. **Alat Bantu Lokal, Bukan Jaminan Mutlak:** PAPIC Vault menggunakan enkripsi standar industri dan berjalan tanpa internet, namun tidak ada perangkat lunak di dunia yang dapat menjamin keamanan 100% mutlak terhadap seluruh risiko fisik maupun peretasan tingkat perangkat.
2. **Keamanan Perangkat di Tangan Anda:** Keamanan brankas bergantung langsung pada keamanan kunci layar ponsel Anda, kerahasiaan PIN, serta kewaspadaan dari aplikasi berbahaya (terutama pada perangkat yang di-*root* atau dimodifikasi).
3. **Salinan Fisik untuk Dokumen Sangat Vital:** Jangan menjadikan aplikasi digital sebagai satu-satunya tempat penyimpanan informasi kritis yang tak tergantikan. Dokumen asli, *seed phrase* utama bernilai besar, atau catatan darurat keluarga sangat disarankan tetap memiliki salinan fisik di tempat aman yang terpisah.
4. **Kerahasiaan Recovery Phrase Offline:** 12 kata *Recovery Phrase* adalah kunci pemulihan tertinggi Anda. Catat secara manual di atas kertas/pelat fisik, simpan di lokasi aman, jangan difoto ke galeri cloud, dan jangan pernah dibagikan kepada siapa pun.
5. **Konsekuensi Kehilangan Tanpa Server:** Karena PAPIC Vault bekerja 100% offline tanpa server pusat, **tidak ada tim dukungan atau fitur "Lupa Akun via Email"** yang bisa membuka data Anda. Kehilangan perangkat, lupa PIN, dan kehilangan 12 kata *Recovery Phrase* sekaligus akan mengakibatkan kehilangan akses permanen terhadap data.

### 21.2 Pertanyaan & Konfirmasi Risiko Interaktif
Sebelum tombol **"Lanjutkan Pembuatan Brankas"** aktif, pengguna melewati kartu konfirmasi interaktif (`Checkbox` sesuai spesifikasi `design.md §10.10`, tinggi sentuh ≥ 48 dp, dilengkapi sub-penjelasan 1 kalimat per butir):

| # | Pernyataan Konfirmasi Aktif Pengguna | Mekanisme UI | Tujuan Spesifik |
|---|---|---|---|
| **Q1** | *"Saya memahami tidak ada aplikasi yang dapat menjamin keamanan 100%, dan saya bertanggung jawab menjaga keamanan perangkat serta PIN saya."* | Checkbox wajib | Menetapkan ekspektasi realistis & disiplin perangkat |
| **Q2** | *"Saya memahami bahwa PAPIC Vault bekerja 100% offline tanpa cloud otomatis, sehingga saya perlu membuat Backup Terenkripsi secara berkala."* | Checkbox wajib | Mencegah kesalahpahaman bahwa data tersinkron otomatis ke akun Google/server |
| **Q3** | *"Saya bersedia mencatat 12 kata Recovery Phrase di media fisik secara offline dan tidak menyimpannya di chat, email, atau tangkapan layar."* | Checkbox wajib | Menyiapkan pengguna sebelum layar 12 kata muncul |
| **Q4** | *"Saya memahami bahwa kehilangan perangkat/PIN sekaligus kehilangan Recovery Phrase dan file backup akan membuat data tidak dapat dipulihkan selamanya."* | Checkbox wajib | Edukasi sifat kriptografi *zero-backdoor* |
| **Q5** | *"Saya memahami informasi yang sangat kritis sebaiknya tetap memiliki salinan fisik cadangan di tempat aman."* | Checkbox wajib | Mitigasi risiko kegagalan tunggal (*single point of failure*) |

### 21.3 Evaluasi & Penetapan Urutan Alur Onboarding
Urutan alur dievaluasi dan disempurnakan menjadi **8 langkah terfokus** agar aman dari kehilangan state sekaligus ergonomis:

```text
1. Welcome & Mode Choice ("Buat Brankas Baru" vs "Pulihkan Backup .pvault")
   ↓
2. Privacy & Offline Architecture Introduction (Penjelasan singkat 100% lokal & tanpa internet)
   ↓
3. Security Disclaimer & Interactive Risk Acknowledgement (5 Checkbox Konfirmasi Q1–Q5)
   ↓
4. Initial Family Vault Setup (Konfirmasi nama profil utama, default: "Saya")
   ↓
5. PIN Setup & Confirmation (Pembuatan PIN 6-digit + Konfirmasi ulang)
   ↓
6. Recovery Phrase Generation & Display (12 kata BIP39 dengan proteksi FLAG_SECURE)
   ↓
7. Recovery Phrase Ownership Verification (Kuis interaktif 4 posisi kata acak -> Finalisasi Atomik Brankas)
   ↓
8. Optional Biometric Activation ("Aktifkan Sidik Jari/Wajah?" -> Lewati atau Aktifkan) → Masuk ke HOME
```

> **Alasan Penyempurnaan Urutan:** Meletakkan aktivasi opsional Biometrik di langkah 8 (setelah *Recovery Phrase* diverifikasi dan brankas difinalisasi secara atomik di langkah 7) memastikan fokus pengguna tidak terpecah antara mencatat 12 kata kritis dan dialog sistem OS Android, serta menjamin brankas baru benar-benar tersimpan ke disk hanya setelah pengguna membuktikan telah mencatat ke-12 kata tersebut.

---

## 22. Home & Application Navigation

### 22.1 Evaluasi Penyederhanaan Navigasi Utama
Konsep awal menyebutkan 9 area (*Home, Family Profiles, Notes, Credentials, Favorites, Search, Backup & Restore, Security Settings, General Settings*). Sesuai aturan mutlak `docs/design.md §10.15` & `§15.1` (**dilarang memakai Navigation Drawer/Hamburger**, dan **Bottom Navigation wajib 3–5 destinasi dengan rekomendasi 4 item**), kesembilan area disatukan secara bersih ke dalam **4 Destinasi Bottom Navigation**:

| Tab Bottom Nav | Label UI | Ikon (`Material Symbols Rounded`) | Cakupan Fungsi & Sub-Layar |
|---|---|---|---|
| **Tab 1** | **Beranda** | `home` (outline / filled) | Pusat **Family Profiles** (lihat semua profil, pilih profil aktif, tambah/kelola profil, jumlah item per profil), pintasan **Favorit** lintas kategori, indikator kesehatan **Backup Terakhir**, tombol **Kunci Cepat**, dan tombol **Pencarian Global/Profil** di Top Bar. |
| **Tab 2** | **Kredensial** | `encrypted` / `key` | Daftar & filter seluruh **6 Kategori Kredensial** milik profil aktif (via *Segmented Pill Tabs*: *Semua, Favorit, Identitas, Finansial, Akun, Kripto, Pribadi, Kustom*), pencarian instan, dan tombol FAB `+` untuk menambah kredensial baru. |
| **Tab 3** | **Catatan** | `description` / `sticky_note_2` | Seluruh **Personal Notes** milik profil aktif, filter *Semua / Favorit / Kategori / Tag*, pengurutan, pencarian catatan, dan tombol FAB `+` untuk membuat catatan baru. |
| **Tab 4** | **Pengaturan** | `shield_person` / `settings` | Mengelompokkan secara rapi: **(1) Backup & Restore (`.pvault`)**, **(2) Keamanan Brankas** (PIN, Biometrik, Auto-lock, Rotasi Recovery Phrase, Privasi Layar/Clipboard), **(3) Kelola Profil & Kategori Kustom**, dan **(4) Umum & Informasi Privasi**. |

### 22.2 Anatomi Layar Home (Pusat Family Vault)
Mengikuti komposisi `docs/Referensi UI.png` dan `docs/design.md`:
1. **Top App Bar Transparan (56 dp):** Avatar/identitas brankas di kiri, ikon **Pencarian Cepat (`search`)** dan ikon **Kunci Brankas Seketika (`lock`)** bergaya *glass button* di kanan.
2. **Hero Header (Zona Cahaya `hero.strong`):** Sapaan tenang (`typography.display.medium`), ringkasan status brankas (mis. *"Brankas Keluarga Terlindungi · Offline"*), serta chip status cadangan terakhir.
3. **Section Utama — Profil Keluarga (Grid 2 Kolom `card.feature`):**
   - Setiap kartu menampilkan avatar/ikon di sudut kiri atas (40×40 dp, radius 12 dp), nama profil (`subheading`), penanda **● Aktif** pada profil terpilih, dan jumlah total item (`numeric.medium` / metadata *"8 Kredensial · 3 Catatan"*).
   - Ketuk kartu untuk mengaktifkan profil (atau membuka ringkasan profil); kartu terakhir / tombol aksi jelas untuk **"+ Tambah Anggota"**.
4. **Section Pintasan — Disematkan & Favorit Profil Aktif:** Daftar ringkas item favorit milik profil yang sedang dipilih untuk akses 1 ketukan.

---

## 23. Privacy-Focused UI/UX

1. **Masking Bertingkat & Auto-Hide:**
   - Nomor kartu/rekening/NIK menampilkan maksimal 4 digit terakhir (`•••• •••• •••• 4821`), sementara password, CVV, PIN, *private key*, dan *seed phrase* ditutup penuh (`••••••••••••`).
   - Setiap field yang dibuka dengan tombol mata (`Tampilkan`) memiliki timer **auto-hide 30 detik** dan langsung tertutup kembali seketika jika pengguna melakukan *scroll* menjauh, berpindah layar, atau aplikasi masuk ke `ON_PAUSE`.
2. **Kebijakan Clipboard Aman:**
   - Menyertakan `PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }` pada Android 13+ (API 33+) agar OS Android menyembunyikan teks dari popup pratinjau papan klip di sudut bawah layar.
   - Menampilkan indikator hitungan mundur halus (*Toast/Pill*: *"Kata sandi disalin · Dihapus dalam 30 dtk"*) dan menimpa isi papan klip dengan data kosong saat waktu habis (jika *clip* terakhir masih milik PAPIC Vault).
3. **Proteksi Screenshot & Recent Apps:**
   - `window.setFlags(FLAG_SECURE, FLAG_SECURE)` dipasang sebelum `setContent {}` di `MainActivity` sehingga berlaku di seluruh layar aplikasi dan dialog.
   - Saat siklus hidup memasuki `ON_PAUSE` / kehilangan fokus jendela, Composable tingkat akar menampilkan kanvas penutup penuh `#070B12` dengan simbol gembok monokrom PAPIC sebelum OS mengambil cuplikan layar *Recent Apps*.
4. **Penanganan Notifikasi Privasi:**
   - Aplikasi secara default **tidak mengirim notifikasi sistem apa pun** (dan tidak meminta izin `POST_NOTIFICATIONS`). Pengingat jadwal backup ditampilkan secara tenang sebagai *Inline Banner* di dalam layar Beranda saat pengguna membuka aplikasi.
5. **Konfirmasi Aksi Destruktif Berlapis:**
   - Menghapus 1 catatan/kredensial: Dialog destruktif (`design.md §11.2`, tombol merah `error.main` dengan kata kerja spesifik *"Hapus Kredensial"*).
   - Menghapus profil keluarga berisi data / menimpa seluruh brankas saat *Restore Replace* / *Reset Total Brankas*: Wajib **Re-Auth Biometrik/PIN + Konfirmasi Ketik Kata Spesifik** + penjelasan dampak permanen yang tidak dapat dibatalkan.
6. **Secure Empty States:**
   - Layar kosong tidak pernah menampilkan contoh kredensial palsu yang membingungkan; menggunakan ilustrasi garis monokrom *steel-blue* 96 dp (`design.md §10.26`), judul jelas (mis. *"Belum Ada Kredensial untuk Ayah"*), penjelasan singkat bahwa seluruh data yang ditambahkan dienkripsi secara lokal, dan 1 tombol aksi relevan.

---

## 24. Design System Integration (`docs/design.md` Alignment & Gap Recommendations)

> **Catatan Kepatuhan Aturan Eksekusi:** Sesuai aturan tugas PRD ini, file `docs/design.md` **tidak diedit secara langsung** pada tahap ini. Seluruh keputusan produk pada PRD ini mematuhi 100% token dan aturan `R1`–`R18` pada `docs/design.md`, sementara daftar konfirmasi audit serta komponen khusus brankas yang belum diatur di `design.md v1.0.0` didokumentasikan di bawah ini sebagai spesifikasi resmi untuk pembaruan `design.md v1.1.0` setelah *Approval Gate*.

### 24.1 Konfirmasi Tabel Audit Proyek `design.md §1.3` (A1–A9)
| Kode di `design.md` | Pertanyaan Audit Awal | Resolusi Berdasarkan Audit & Arah Produk Baru |
|---|---|---|
| **A1** | Daftar halaman & fitur final | Onboarding Privasi, Unlock (PIN/Biometrik), Recovery 12 Kata, Beranda (Family Profiles), Kredensial (6 Kategori + Kustom), Catatan, Pencarian, Backup/Restore, Pengaturan Keamanan. |
| **A2** | Jumlah destinasi navigasi utama | **4 item Bottom Navigation**: *Beranda*, *Kredensial*, *Catatan*, *Pengaturan* (sesuai default rekomendasi `design.md`). |
| **A3** | Apakah ada tabel data lebar | Tabel 5 kolom web lama (`VaultListItem`) **dihapus** dan dikonversi penuh menjadi *List Item 2 baris* (`72 dp`) & *Feature Card* tanpa scroll horizontal. |
| **A4** | Pola autentikasi | **PIN 6-Digit + Native `BiometricPrompt` + 12-Word BIP39 Recovery** (menggantikan Supabase Email/OTP & Master Password web). `FLAG_SECURE` **wajib aktif default**. |
| **A5** | Tipe file/lampiran | Foto (`JPG`, `PNG`, `WEBP`) & dokumen `PDF` maks. 15 MB per file via Android Photo Picker / SAF, disimpan terenkripsi. |
| **A6** | Aksi destruktif | Hapus item, hapus profil keluarga, rotasi *recovery phrase*, *restore replace*, dan *reset total brankas* memakai varian dialog destruktif §11.2. |
| **A7** | Teknologi Android | Direkomendasikan **Kotlin + Jetpack Compose** dengan modul terpisah `:core:designsystem`. |
| **A8** | Mode terang dibutuhkan? | **Tidak.** Ditetapkan **Dark-Only** (`#070B12`), mematikan *Material You Dynamic Color*. |
| **A9** | Dukungan tablet/foldable | Prioritas utama ponsel (*Compact* 360–599 dp); tetap adaptif ke *Navigation Rail* & batas lebar konten pada layar ≥ 600 dp sesuai §16. |

### 24.2 Rekomendasi Komponen Baru untuk `design.md` v1.1.0 (Memakai Token Existing)
Komponen khusus keamanan berikut belum dirinci pada `design.md §10` dan direkomendasikan ditambahkan dengan memakai token resmi yang sudah ada:
1. **PIN Keypad & Indicator Dots (`§10.31` usulan):**
   - *PIN Dots:* 6 lingkaran `12 dp` dengan jarak `16 dp` (`spacing.4`); kosong = border `1.5 dp` `color.border.strong`; terisi = fill solid `#FFFFFF` (scale animasi `100 ms`); error = warna `color.error.main` + animasi guncang horizontal `±8 dp` selama `250 ms` + teks sisa percobaan di bawahnya.
   - *Tactile Numeric Keypad:* Grid 3×4 tombol bulat/membulat `72 × 60 dp` (`radius.lg` 20 dp), fill `color.surface.card` (`#FFFFFF α5%`), teks angka `typography.numeric.large` (`32 sp`, `tnum`, `color.text.primary`), kiri bawah = ikon **Biometrik** (`24 dp`), kanan bawah = ikon **Backspace** (`24 dp`), feedback sentuh `interactive.pressed` + haptic ringan.
2. **12-Word Recovery Phrase Grid & Verification Slots (`§10.32` usulan):**
   - Grid 2 kolom × 6 baris (`gap 12 dp`); tiap sel tinggi `48 dp`, `radius.sm` (`12 dp`), fill `color.surface.input` (`#FFFFFF α6%`), border `color.border.default`; indeks nomor `01`–`12` memakai `typography.metadata` `color.text.tertiary`, kata memakai `JetBrains Mono` `15/16 sp` `color.text.primary`.
   - State default tertutup kabut (*blur* / dot mask) dengan overlay kartu tombol sekunder *"Tahan/Ketuk untuk Menampilkan 12 Kata"*.
3. **Secret Field Row (`§10.33` usulan):**
   - Kartu field di layar detail (`surface.card`, `radius.md` 16 dp, padding `16 dp`): label atas `typography.input.label` `color.text.tertiary`, nilai rahasia `JetBrains Mono` (`•••• ••••`), trailing 2 *Icon Button* `48 dp` hit area (*Lihat/Re-Auth* & *Salin*). Untuk field Tier-1 `CRITICAL`, tampilkan lencana kecil `chip.status` `Warning/Info` berlabel *"Perlu Verifikasi"*.
4. **Family Profile Card & Context Switcher Pill (`§10.34` usulan):**
   - Di Home menggunakan `card.feature` (`design.md §10.13`) dengan avatar `40 dp` di kiri atas; profil aktif memakai `surface.card-strong` + border `color.interactive.focus` (`1.5 dp`) + chip status `● Aktif`.
   - Di layar Kredensial/Catatan menggunakan pill kompak tinggi `36 dp` (hit area `48 dp`, `radius.pill`, `surface.glass`) di Top App Bar untuk berpindah profil via *Bottom Sheet*.
5. **Vault Lock & Cooldown Screen (`§10.35` usulan):**
   - Menggunakan latar `gradient.background.hero` varian `hero.strong`, ikon gembok monokrom dalam container kaca `56 dp`, sapaan tenang, *PIN Dots* + *Keypad*, serta *Inline Banner* `warning.container` yang menampilkan hitung mundur `MM:SS` (`tabular-nums`) saat berada dalam masa *cooldown*.
6. **Clipboard Countdown Pill & Recent Apps Privacy Veil (`§12.5` & `§15.8` usulan):**
   - Toast/pill bawah dengan indikator waktu mundur `30 dtk` (`tnum`) dan aksi *"Hapus Sekarang"* saat kredensial disalin; serta spesifikasi layar tirai privasi solid `#070B12` saat `ON_PAUSE`.

---

## 25. Data Model

### 25.1 Diagram Relasi Entitas Lokal (SQLCipher + Room)

```mermaid
erDiagram
    FAMILY_PROFILES ||--o{ NOTES : owns
    FAMILY_PROFILES ||--o{ CREDENTIALS : owns
    FAMILY_PROFILES ||--o{ TAGS : scopes
    CATEGORIES ||--o{ NOTES : classifies
    CATEGORIES ||--o{ CREDENTIALS : classifies
    CREDENTIALS ||--o{ CREDENTIAL_FIELDS : contains
    NOTES ||--o{ NOTE_TAGS : tagged_with
    TAGS ||--o{ NOTE_TAGS : applies_to
    CREDENTIALS ||--o{ CREDENTIAL_TAGS : tagged_with
    TAGS ||--o{ CREDENTIAL_TAGS : applies_to
    NOTES ||--o{ ATTACHMENTS : attaches
    CREDENTIALS ||--o{ ATTACHMENTS : attaches
```

### 25.2 Definisi Tabel Utama Room (`vault.db` — Terenkripsi SQLCipher)

1. **`family_profiles`**
   - `id`: `TEXT PRIMARY KEY` (UUID v4)
   - `name`: `TEXT NOT NULL` (indeks unik *case-insensitive*)
   - `relationship_label`: `TEXT`
   - `avatar_type`: `TEXT NOT NULL` (`MONOGRAM` | `ICON` | `PHOTO`)
   - `avatar_value`: `TEXT` (kode ikon atau `blob_id` foto terenkripsi)
   - `is_primary`: `INTEGER NOT NULL DEFAULT 0`
   - `require_reauth`: `INTEGER NOT NULL DEFAULT 0`
   - `sort_order`: `INTEGER NOT NULL DEFAULT 0`
   - `created_at`: `INTEGER NOT NULL` (Epoch millis)
   - `updated_at`: `INTEGER NOT NULL`

2. **`categories`** *(Mendukung kategori sistem maupun Custom Secure Record Templates)*
   - `id`: `TEXT PRIMARY KEY`
   - `scope_type`: `TEXT NOT NULL` (`CREDENTIAL` | `NOTE`)
   - `system_code`: `TEXT` (`IDENTITY` | `FINANCIAL` | `LOGIN` | `CRYPTO` | `PERSONAL_INFO` | `CUSTOM` | `NULL`)
   - `name`: `TEXT NOT NULL`
   - `icon_name`: `TEXT NOT NULL`
   - `is_system`: `INTEGER NOT NULL DEFAULT 0`
   - `field_schema_json`: `TEXT` *(definisi urutan & tipe field default untuk kategori kustom)*
   - `sort_order`: `INTEGER NOT NULL DEFAULT 0`

3. **`notes`**
   - `id`: `TEXT PRIMARY KEY`
   - `profile_id`: `TEXT NOT NULL REFERENCES family_profiles(id) ON DELETE CASCADE`
   - `category_id`: `TEXT REFERENCES categories(id) ON DELETE SET NULL`
   - `title`: `TEXT NOT NULL`
   - `body_text`: `TEXT` *(kosong jika `sensitivity_tier = 'CRITICAL'`, disimpan di `enc_body`)*
   - `enc_body`: `BLOB` *(AES-256-GCM ciphertext + IV + tag dengan AAD `id || profile_id`)*
   - `sensitivity_tier`: `TEXT NOT NULL DEFAULT 'STANDARD'` (`STANDARD` | `CRITICAL`)
   - `is_favorite`: `INTEGER NOT NULL DEFAULT 0`
   - `is_pinned`: `INTEGER NOT NULL DEFAULT 0`
   - `created_at`: `INTEGER NOT NULL`
   - `updated_at`: `INTEGER NOT NULL`
   - *Indeks:* `idx_notes_profile_updated(profile_id, is_pinned DESC, updated_at DESC)` + tabel pendamping `notes_fts` (FTS4 untuk pencarian instan judul & isi standar).

4. **`credentials`**
   - `id`: `TEXT PRIMARY KEY`
   - `profile_id`: `TEXT NOT NULL REFERENCES family_profiles(id) ON DELETE CASCADE`
   - `category_type`: `TEXT NOT NULL` (`IDENTITY` | `FINANCIAL` | `LOGIN` | `CRYPTO` | `PERSONAL_INFO` | `CUSTOM`)
   - `custom_category_id`: `TEXT REFERENCES categories(id) ON DELETE SET NULL`
   - `subtype_code`: `TEXT` *(mis. `KTP`, `PASSPORT`, `DEBIT_CARD`, `SELF_CUSTODY_WALLET`)*
   - `title`: `TEXT NOT NULL` *(mis. "BCA Tahapan", "KTP Ayah")*
   - `subtitle_preview`: `TEXT` *(ringkasan aman untuk tampilan list, mis. `"•••• 8821"` atau `"rahmat@email.com"`, tidak pernah berisi nilai rahasia utuh)*
   - `brand_icon_key`: `TEXT` *(kunci aset ikon offline lokal atau `NULL` untuk monogram)*
   - `is_favorite`: `INTEGER NOT NULL DEFAULT 0`
   - `is_pinned`: `INTEGER NOT NULL DEFAULT 0`
   - `expiry_epoch`: `INTEGER` *(opsional untuk peringatan masa berlaku KTP/Paspor/SIM/Kartu)*
   - `last_accessed_at`: `INTEGER`
   - `created_at`: `INTEGER NOT NULL`
   - `updated_at`: `INTEGER NOT NULL`
   - *Indeks:* `idx_cred_profile_cat(profile_id, category_type, is_pinned DESC, updated_at DESC)`

5. **`credential_fields`** *(Menyimpan seluruh field terstruktur maupun field kustom per item)*
   - `id`: `TEXT PRIMARY KEY`
   - `credential_id`: `TEXT NOT NULL REFERENCES credentials(id) ON DELETE CASCADE`
   - `field_key`: `TEXT NOT NULL` *(mis. `nik`, `card_number`, `password`, `seed_phrase`, `custom_1`)*
   - `field_label`: `TEXT NOT NULL`
   - `field_type`: `TEXT NOT NULL` (`TEXT` | `SECRET` | `CRITICAL_SECRET` | `MULTILINE` | `NUMBER` | `DATE` | `URL`)
   - `sensitivity_tier`: `TEXT NOT NULL` (`STANDARD` | `MASKED` | `CRITICAL`)
   - `plain_value`: `TEXT` *(hanya terisi untuk `STANDARD` agar dapat diindeks pencarian bila diizinkan; `NULL` untuk `MASKED` dan `CRITICAL`)*
   - `enc_value`: `BLOB` *(AES-256-GCM ciphertext + 12B IV + 16B Tag untuk seluruh field `MASKED` & `CRITICAL`, AAD = `credential_id || profile_id || field_key`)*
   - `masked_hint`: `TEXT` *(opsional, mis. `"•••• 4821"` tanpa membuka `enc_value`)*
   - `sort_order`: `INTEGER NOT NULL`

6. **`tags`**, **`note_tags`**, **`credential_tags`**
   - `tags(id, profile_id, name, created_at)` dengan constraint `UNIQUE(profile_id, name)` agar tag antar-anggota keluarga tetap rapi, serta tabel relasi *many-to-many* `ON DELETE CASCADE`.

7. **`attachments`**
   - `id`: `TEXT PRIMARY KEY` (`blob_uuid`)
   - `profile_id`: `TEXT NOT NULL REFERENCES family_profiles(id) ON DELETE CASCADE`
   - `owner_type`: `TEXT NOT NULL` (`CREDENTIAL` | `NOTE`)
   - `owner_id`: `TEXT NOT NULL`
   - `display_name`: `TEXT NOT NULL` *(terenkripsi di dalam SQLCipher)*
   - `mime_type`: `TEXT NOT NULL`
   - `byte_size`: `INTEGER NOT NULL`
   - `sha256_plaintext`: `TEXT NOT NULL` *(verifikasi integritas saat dekripsi & backup)*
   - `blob_filename`: `TEXT NOT NULL` (`<uuid>.bin`)
   - `created_at`: `INTEGER NOT NULL`

8. **Proto DataStore (`vault_header.pb` — Di Luar SQLite):**
   - `vault_uuid`, `onboarding_completed`, `disclaimer_version_accepted`, `pin_salt`, `pin_wrapped_dek_hw`, `bio_enabled`, `bio_wrapped_dek`, `recovery_salt`, `recovery_wrapped_dek`, `recovery_iv`, `failed_pin_attempts`, `cooldown_until_elapsed_realtime`, `cooldown_until_epoch`, `auto_lock_timeout_sec`, `clipboard_clear_sec`, `last_backup_at_epoch`, `active_profile_id`.

---

## 26. User Flow

### 26.1 Alur 1 — First-Time Onboarding & Inisialisasi Brankas

```mermaid
flowchart TD
    A["Buka Aplikasi Pertama Kali"] --> B{"Pilih Mode Awal"}
    B -->|"Buat Brankas Baru"| C["Intro Privasi & Arsitektur Offline"]
    B -->|"Pulihkan Backup"| R["Alur Restore .pvault (§26.3)"]
    C --> D["Security Disclaimer & 5 Checkbox Risiko"]
    D -->|"Semua 5 Dicentang"| E["Buat Profil Utama (Default: 'Saya')"]
    E --> F["Buat PIN 6-Digit + Konfirmasi Ulang"]
    F --> G["Generate 128-bit Entropy -> Tampilkan 12 Kata BIP39"]
    G --> H["Kuis Verifikasi Kepemilikan (4 Posisi Kata Acak)"]
    H -->|"Jawaban Salah"| G
    H -->|"Jawaban Tepat"| I["Finalisasi Atomik: Bungkus DEK ke Slot PIN & Recovery + Buat DB"]
    I --> J{"Sensor Biometrik Tersedia?"}
    J -->|"Ya"| K["Tawarkan Aktivasi BiometricPrompt"]
    J -->|"Tidak"| L["Masuk ke Beranda (Home)"]
    K --> L
```

### 26.2 Alur 2 — Pembukaan Harian, Fallback PIN, dan Lupa PIN

```mermaid
flowchart TD
    U1["Aplikasi Dibuka / Bangun dari Auto-Lock"] --> U2{"Dalam Masa Cooldown?"}
    U2 -->|"Ya"| U3["Tampilkan Hitung Mundur Cooldown + Opsi Pulihkan 12 Kata"]
    U2 -->|"Tidak"| U4{"Biometrik Aktif & Valid?"}
    U4 -->|"Ya"| U5["Tampilkan BiometricPrompt (CryptoObject)"]
    U4 -->|"Tidak"| U6["Tampilkan PIN Keypad 6-Digit"]
    U5 -->|"Sukses"| U7["Unwrap DEK -> Buka SQLCipher -> Home"]
    U5 -->|"Batal / Gagal / KeyInvalidated"| U6
    U6 -->|"PIN Benar"| U8["Reset Counter Gagal -> Unwrap DEK -> Home"]
    U6 -->|"PIN Salah"| U9["Tambah Counter Gagal -> Evaluasi Cooldown (5x = 30 dtk, dst.)"]
    U6 -->|"Ketuk 'Lupa PIN?'"| U10["Masukkan 12 Kata Recovery Phrase"]
    U10 -->|"Valid & GCM Tag Cocok"| U11["Unwrap DEK dari Slot Recovery -> Buat PIN Baru -> Home"]
```

### 26.3 Alur 3 — Backup Offline & Restore di Perangkat Baru

```mermaid
sequenceDiagram
    actor User as Pengguna
    participant App as PAPIC Vault
    participant Crypto as Crypto & Storage Engine
    participant SAF as Android File Picker (SAF)

    Note over User,SAF: ALUR BACKUP (.pvault)
    User->>App: Buka Pengaturan > Buat Backup
    App->>User: Minta Re-Autentikasi (Biometrik / PIN)
    User->>App: Verifikasi Berhasil
    App->>SAF: ACTION_CREATE_DOCUMENT (papic-vault-backup.pvault)
    SAF-->>App: OutputStream URI lokasi pilihan
    App->>Crypto: Kemas Profil+Catatan+Kredensial+Lampiran + Manifest SHA-256
    Crypto->>Crypto: Enkripsi Streaming AES-256-GCM + Ikatan Header Slot Recovery
    Crypto->>SAF: Tulis stream terenkripsi & tutup atomik
    App-->>User: Status Sukses + Perbarui waktu "Backup Terakhir"

    Note over User,SAF: ALUR RESTORE DI PERANGKAT BARU
    User->>App: Pilih "Pulihkan dari Cadangan" & setujui Disclaimer
    App->>SAF: ACTION_OPEN_DOCUMENT (.pvault)
    SAF-->>App: InputStream URI berkas
    App->>User: Minta input 12 Kata Recovery Phrase
    User->>App: Masukkan 12 kata (dengan validasi checksum BIP39)
    App->>Crypto: Argon2id -> Unwrap DEK -> Dekripsi ke folder staging
    Crypto->>Crypto: Verifikasi seluruh hash SHA-256 di manifest.json
    Crypto->>App: Commit atomik ke Room SQLCipher & Blob Store
    App->>User: Minta pembuatan PIN 6-Digit lokal baru (+ Biometrik)
    App-->>User: Seluruh Profil Keluarga & Data Pulih di Beranda
```

---

## 27. Error Handling

Prinsip utama penanganan galat (selaras dengan `docs/design.md §10.27` & `§12`): setiap pesan kesalahan harus menjelaskan **(1) Apa yang terjadi**, **(2) Mengapa itu terjadi**, dan **(3) Langkah konkret yang dapat dilakukan pengguna**—tanpa menampilkan *stack trace* atau kode kriptografi mentah.

| Domain | Kondisi Error | Respons Sistem & Tampilan UI |
|---|---|---|
| **Autentikasi PIN** | PIN salah / Cooldown aktif | Inline error di bawah titik PIN + sisa percobaan; saat *cooldown*, keypad dinonaktifkan dan *Banner* hitung mundur `MM:SS` tampil bersama tautan *"Pulihkan dengan 12 Kata"*. |
| **Biometrik** | Sidik jari berubah di pengaturan OS (`KeyPermanentlyInvalidatedException`) | Hapus slot biometrik lama tanpa menyentuh data brankas, arahkan ke PIN Keypad dengan *Inline Info*: *"Data sidik jari perangkat berubah. Masukkan PIN untuk membuka brankas dan aktifkan ulang biometrik."* |
| **Recovery Phrase** | Salah ketik kata / urutan tertukar | Tandai kotak nomor kata yang tidak ada di kamus BIP39 secara instan; jika *checksum* gagal, tampilkan *"Periksa kembali ejaan atau urutan ke-12 kata Anda"* sebelum menjalankan Argon2id. |
| **Penyimpanan Lokal** | Penyimpanan penuh (`SQLiteFullException` / `IOException`) | Tangkap di repository layer, batalkan transaksi tanpa merusak baris lama, tampilkan dialog informasional jumlah ruang kosong yang dibutuhkan. |
| **Lampiran File** | File > 15 MB, format tidak didukung, atau URI dicabut | Validasi ukuran & MIME dari kursor SAF sebelum menyalin; tampilkan error inline pada kartu lampiran dengan tombol *"Pilih Berkas Lain"*. |
| **Integritas Database** | Korupsi penyimpanan fisik perangkat | Jika pembukaan SQLCipher gagal meskipun `DEK` valid dari *Slot PIN*, tampilkan layar *Critical Error* dengan opsi mengarahkan pengguna ke alur **Pulihkan dari Berkas Backup (`.pvault`)**. |

---

## 28. Security Threat Model

### 28.1 Aset yang Dilindungi
1. Nilai rahasia Tier-1 & Tier-2 (*Seed phrase* kripto, *private key*, password, CVV, PIN bank, NIK/KK, lampiran KTP).
2. Struktur dan metadata pribadi keluarga (nama anggota keluarga, daftar bank/aset yang dimiliki, isi catatan pribadi).
3. Kunci enkripsi utama (`DEK`), `RKEK`, dan 12 kata *Recovery Phrase*.
4. Berkas cadangan eksternal (`.pvault`) yang disimpan pengguna di flashdisk/komputer/penyimpanan eksternal.

### 28.2 Matriks Ancaman & Mitigasi (STRIDE-Informed)

| Ancaman / Skenario Penyerang | Risiko | Mitigasi Arsitektural pada PAPIC Vault |
|---|---|---|
| **Pencurian Ponsel dalam Keadaan Terkunci** | Tinggi | FBE Android + SQLCipher AES-256 tertutup + `DEK` tidak ada di RAM + kunci pembungkus PIN terikat chip TEE/StrongBox. |
| **Ponsel Direbut sesaat setelah Terbuka / Dipinjam** | Tinggi | Auto-lock cepat, kunci seketika saat layar mati, opsi *Kunci Profil* per anggota keluarga, dan wajib **Re-Auth Biometrik/PIN** untuk melihat field `CRITICAL` atau mengekspor backup. |
| **Shoulder Surfing / Spyware Perekam Layar** | Sedang–Tinggi | Semua nilai rahasia tertutup (*masked*) secara default + auto-hide 30 dtk + `FLAG_SECURE` di seluruh aplikasi + tirai gelap `#070B12` di *Recent Apps*. |
| **Aplikasi Lain Mengintip Clipboard** | Sedang | Android 12+ membatasi pembacaan clipboard latar belakang + `EXTRA_IS_SENSITIVE` menyembunyikan popup + pembersihan clipboard otomatis 30 detik. |
| **Kebocoran File Backup `.pvault` dari Flashdisk / Cloud Manual** | Tinggi | File `.pvault` murni terenkripsi AES-256-GCM yang kuncinya diturunkan melalui Argon2id (64 MiB) dari 128-bit entropi 12 kata BIP39—secara komputasi mustahil didekripsi tanpa ke-12 kata tersebut. |
| **Eksfiltrasi Jaringan Diam-diam / Supply-Chain SDK** | Tinggi | Penghapusan mutlak `android.permission.INTERNET` di `AndroidManifest.xml` (`tools:node="remove"`), 0 SDK iklan/analytics/crash-reporting, dan aset font/ikon 100% dibundel lokal. |
| **Manipulasi Jam Perangkat untuk Melewati Lockout PIN** | Sedang | Perhitungan *cooldown* menggabungkan jam monotonik kernel (`elapsedRealtime`) dan pencatatan berlapis sehingga memajukan jam sistem tidak membuka kunci lebih cepat. |

### 28.3 Batasan Residual Risk (Transparansi Kejujuran Teknis)
Sesuai prinsip transparansi produk, risiko residual berikut berada di luar kemampuan mitigasi penuh aplikasi ruang pengguna (*user-space*) dan wajib diedukasikan lewat *Disclaimer*:
1. **Perangkat yang Sudah Di-*Root* Aktif dengan Kernel/Frida Hooking Live:** Jika ponsel pengguna telah disusupi malware berhak akses `root` *pada saat pengguna sedang mengetik atau membuka rahasia di layar*, proses root dapat membaca memori aplikasi secara langsung. Aplikasi akan menampilkan *Warning Banner* non-blokir jika mendeteksi indikasi lingkungan `root` / bootloader tidak aman.
2. **Paksaan Fisik (*Coercion*) atau Kehilangan Serentak Seluruh Kunci & Backup:** Tidak ada sistem kriptografi tanpa *backdoor* yang dapat memulihkan data bila pengguna kehilangan perangkat sekaligus 12 kata *Recovery Phrase*.

---

## 29. Non-Functional Requirements & Technical Stack Recommendation

### 29.1 Perbandingan Pendekatan Teknologi Menuju Native Android

| Kriteria Evaluasi | **Kotlin + Jetpack Compose (100% Native)** (**DIREKOMENDASIKAN**) | React Native / Expo | WebView Wrapper (Capacitor atas React+Vite Lama) |
|---|---|---|---|
| **Integrasi `BiometricPrompt` + `CryptoObject` Keystore** | **Kelas Satu (Langsung API OS tanpa bridge)** | Memerlukan modul native pihak ketiga; dukungan `CryptoObject` sering terbatas hanya boolean *auth* | Lemah; bergantung plugin jembatan JS ↔ Java |
| **Keamanan Memori & Zeroization (`ByteArray`)** | **Kuat** (kontrol langsung memori JVM/NDK & SQLCipher C++) | Rahasia melewati jembatan serialisasi JS string *immutable* yang tidak bisa di-*zero-fill* | Sangat rentan; seluruh plaintext berada di heap V8 WebView |
| **Perlindungan Layar, SAF, Insets, Predictive Back** | **100% Native & Deterministik** | Sering mengalami friksi kompatibilitas antar versi Android | Terasa seperti website di dalam kotak aplikasi |
| **Eliminasi Ketergantungan Web Lama yang Bermasalah** | Membangun fondasi bersih bebas *tech debt* & bug UI web lama | Tetap harus menulis ulang 100% komponen HTML/CSS ke komponen RN | Mewarisi layout desktop *Workstation* & Web Crypto JS |
| **Kesesuaian dengan `docs/design.md`** | `design.md` dirancang eksplisit memetakan token ke Jetpack Compose (`Brush`, `Modifier.blur`, `sp`/`dp`) | Harus menerjemahkan ulang token manual | Tidak native |
| **Ukuran APK & Kecepatan Cold Start Offline** | Kecil (~12–18 MB dengan R8), *cold start* sangat cepat | Membawa runtime Hermes + bridge lebih berat | Membawa aset web + inisialisasi Chromium WebView lambat |

### 29.2 Rekomendasi Stack Teknis Final
1. **Bahasa & Concurrency:** **Kotlin 2.x** + **Kotlin Coroutines & Flow**.
2. **UI Toolkit:** **Jetpack Compose** (Material 3 sebagai fondasi perilaku aksesibilitas/insets yang dikustomisasi penuh oleh modul `:core:designsystem` PAPIC Vault sesuai `docs/design.md`).
3. **Dependency Injection:** **Hilt (Dagger)** untuk isolasi siklus hidup komponen kriptografi dan database.
4. **Navigasi:** **Navigation Compose** (Type-Safe Kotlin Serialization routes) dengan dukungan penuh *Predictive Back*.
5. **Penyimpanan Lokal:** **Room Database** + **SQLCipher for Android** + **Proto DataStore** + **Storage Access Framework (SAF)**.
6. **Kriptografi & Keamanan:** **Android Keystore (`KeyGenParameterSpec`)**, **`androidx.biometric:biometric`**, **Google Tink** (AEAD & StreamingAEAD), serta **Argon2id** native/JVM teruji.
7. **Target Platform & Build:** `minSdk = 26` (Android 8.0, mencakup > 97% perangkat aktif dan mendukung Java 8 time/crypto modern), `targetSdk = 35` (Android 15), **R8 Full Mode** pengaburan kode & penyusutan resource aktif pada *release build*, serta `allowBackup="false"`.

### 29.3 Perlakuan terhadap Sistem React + Vite + Supabase Existing
- Karena aplikasi bertransformasi menjadi **100% Offline Native Android** dan hasil audit (§6) menunjukkan bahwa UI web lama berorientasi desktop workstation serta fungsi Supabase dihapus sepenuhnya, **arsitektur React + Vite tidak dipertahankan sebagai aplikasi akhir**.
- Selama pengembangan, kode lama diperlakukan sebagai referensi domain; aset yang relevan (`wordlist.js` BIP39 dan ikon jaringan kripto) dipindahkan ke resource native Android, dan bagi pengguna lama yang telanjur menyimpan data di prototipe web v5/v7 dapat disediakan opsi utilitas konversi JSON satu arah (jika dibutuhkan — lihat Pertanyaan Keputusan di §36).

---

## 30. Accessibility

Selaras penuh dengan `docs/design.md §17` ditambah pengamanan khusus aplikasi brankas:
1. **Kontras Warna Terverifikasi:** Seluruh teks utama (`#F5F7FA` vs `#0B111B` ≈ 17:1) dan sekunder (`#A9B4C2` ≈ 8.5:1) melampaui standar WCAG AA (4.5:1), termasuk di zona `gradient.header.glow`.
2. **Skala Font hingga 200%:** Seluruh ukuran font memakai satuan `sp`; pada font scale > 130%, grid profil 2 kolom di Beranda otomatis beralih menjadi 1 kolom penuh dan tombol berdampingan ditumpuk vertikal tanpa memotong teks.
3. **Target Sentuh & Navigasi:** Seluruh elemen interaktif memiliki area sentuh minimal **48 × 48 dp** dengan jarak antar target ≥ 8 dp; urutan fokus `TalkBack` dan keyboard fisik mengalir logis dari atas ke bawah.
4. **Keamanan Screen Reader (`TalkBack`) untuk Data Rahasia:**
   - Field yang masih berstatus tertutup (`masked`) diumumkan oleh TalkBack sebagai *"Kata sandi tersembunyi, ketuk dua kali pada tombol tampilkan untuk membuka"*, **bukan** membacakan string plaintext tersembunyi ke pengeras suara!
   - Tombol pada *PIN Keypad* mendukung aksesibilitas standar dan menghormati pengaturan privasi pembaca layar sistem Android.
5. **Reduced Motion & Hemat Daya:** Jika pengguna mengaktifkan *Remove animations* di pengaturan Android, seluruh *shimmer*, *stagger*, dan transisi *scale* diganti menjadi *fade* sederhana 100 ms; pada mode hemat daya atau Android < 12, efek *glass blur* otomatis memakai fallback `surface.primary` solid (`#111A27` α 0.92).

---

## 31. Performance Requirements

| Metrik Performa | Target Standar | Kondisi Pengukuran |
|---|---|---|
| **Cold Start ke Layar Unlock** | **≤ 800 ms** | Perangkat kelas menengah (mis. Snapdragon seri 6 / Helio G99) |
| **Unlock via Biometrik → Beranda Tampil** | **≤ 500 ms** | Termasuk `CryptoObject` unwrap `DEK` + inisialisasi koneksi SQLCipher |
| **Unlock via PIN (Derivasi Argon2id)** | **250 ms – 600 ms** | Dikalibrasi agar cukup berat menahan *brute-force*, namun tetap responsif di ponsel pengguna |
| **Pencarian Lokal & Perpindahan Profil** | **≤ 50 ms** | Hingga kapasitas 2.000 kredensial & 1.000 catatan |
| **Frame Rate UI & Scroll Daftar** | **Stabil 60 fps** (≤ 16.6 ms/frame, < 1% *janky frames*) | *Baseline Profiles* aktif; maks. 2 elemen *blur* aktif sesuai *effect budget* `design.md §2.5` |
| **Ekspor / Restore Backup (100 item + 20 MB lampiran)** | **≤ 5 detik** | Operasi berjalan di `Dispatchers.IO` dengan indikator progres deterministik tanpa membekukan UI thread |

---

## 32. Testing Requirements

1. **Cryptographic & BIP39 Unit Tests (Wajib Lulus 100%):**
   - Uji vektor resmi BIP39 (pembangkitan 12 kata, validasi *checksum* valid/invalid, normalisasi NFKD).
   - Uji *round-trip* pembungkusan `DEK` pada ketiga slot (PIN, Biometrik mock/instrumented, Recovery Phrase).
   - Uji deteksi pemalsuan *ciphertext* & ketidakcocokan `AAD` (mengubah `profile_id` atau 1 bit *ciphertext* wajib melempar `GeneralSecurityException`).
2. **Database & Isolation Tests (Android Instrumentation):**
   - Uji isolasi kueri `profile_id` (memastikan 0 kebocoran baris antar profil keluarga pada seluruh DAO).
   - Uji migrasi skema Room dan verifikasi bahwa berkas mentah `vault.db` tidak mengandung substring plaintext apa pun ketika diperiksa secara biner (`strings` check).
3. **Backup & Restore Resilience Tests:**
   - Uji *round-trip* penuh (semua 6 kategori + custom fields + tag + lampiran PDF/JPG) untuk mode *Fresh Restore*, *Merge*, dan *Replace*.
   - Uji *fuzzing/corruption*: file terpotong 50%, 1 byte diubah di header JSON, 1 byte diubah di payload, *phrase* salah, dan simulasi ruang disk penuh.
4. **Security & Lifecycle Tests:**
   - Verifikasi `AndroidManifest.xml` hasil *merged release build* **tidak mengandung izin `INTERNET`**.
   - Uji penguncian otomatis saat layar mati, pindah aplikasi, rotasi layar, serta ketahanan *cooldown* saat jam sistem dimajukan manual.
5. **UI Consistency & Accessibility Tests (Compose Testing):**
   - Verifikasi kepatuhan checklist `docs/design.md §21` pada lebar layar 320 dp, 360 dp, 412 dp, dan skala font 200%.

---

## 33. Acceptance Criteria (Product-Level Release Gate)

Produk PAPIC Vault v1.0 dinyatakan siap rilis apabila seluruh kriteria berikut terpenuhi tanpa pengecualian:
- [ ] **AC-01:** Pemeriksaan APK/AAB rilis (`apkanalyzer manifest permissions`) membuktikan **0 izin jaringan (`INTERNET` absen)**.
- [ ] **AC-02:** Pengguna baru wajib melewati alur *Privacy Disclaimer* & mencentang seluruh 5 pernyataan risiko sebelum dapat membuat PIN atau memulihkan backup.
- [ ] **AC-03:** Unlock harian dengan PIN 6-digit dan `BiometricPrompt` berjalan mulus, dilengkapi *auto-lock*, *background lock*, *Recent Apps veil*, `FLAG_SECURE`, dan *exponential cooldown* yang tahan manipulasi jam.
- [ ] **AC-04:** 12 kata *Recovery Phrase* mematuhi standar BIP39 (dengan *checksum*), diverifikasi dengan kuis urutan kata saat setup, tidak dapat disalin ke clipboard atau di-*screenshot*, dan terbukti dapat memulihkan lupa PIN maupun berkas cadangan `.pvault` secara offline.
- [ ] **AC-05:** Sistem *Family Profiles* di Beranda mampu membuat, mengedit, memilih, dan menghapus profil secara aman dengan pemisahan data ketat antar anggota keluarga.
- [ ] **AC-06:** *Personal Notes* serta keenam kategori *Credential Vault* (*Identity, Financial, Account/Login, Crypto, Personal Info, Custom Secure Records*) + lampiran terenkripsi berfungsi penuh dengan aturan *masking*, *clipboard auto-clear* 30 detik, dan *re-auth* untuk field `CRITICAL`.
- [ ] **AC-07:** Seluruh layar mengimplementasikan token `docs/design.md` secara konsisten dan lulus daftar periksa aksesibilitas (termasuk font 200% dan keamanan pembaca layar TalkBack).

---

## 34. Implementation Phases (Master Implementation Plan)

Rencana implementasi disusun ke dalam **7 Fase Terstruktur** yang disesuaikan secara presisi dengan arsitektur **Offline-First Native Android (Kotlin + Jetpack Compose)**:

### Phase 1 — Project Preparation & Clean Architecture Scaffolding
1. **Tujuan:** Membangun struktur proyek multi-modul Native Android yang bersih, mengonfigurasi *build toolchain*, dan memastikan kebijakan tanpa izin internet sejak hari pertama.
2. **Pekerjaan yang Dilakukan:**
   - Inisialisasi proyek Gradle Kotlin DSL (`Version Catalogs` `libs.versions.toml`) dengan struktur modul: `:app`, `:core:designsystem`, `:core:crypto`, `:core:database`, `:core:model`, `:core:datastore`, `:feature:onboarding`, `:feature:auth`, `:feature:home`, `:feature:credentials`, `:feature:notes`, `:feature:backup`, `:feature:settings`.
   - Konfigurasi `minSdk 26`, `targetSdk 35`, Hilt, Room + SQLCipher, Tink, Proto DataStore, R8 *strict rules*, `allowBackup="false"`, dan blokir `android.permission.INTERNET` di `AndroidManifest.xml`.
   - Pengarsipan rapi kode prototipe web lama (atau penempatan proyek Android di root/direktori terstruktur sesuai persetujuan pemilik produk) serta pemindahan aset offline (`wordlist` BIP39 & ikon jaringan).
3. **Modul Terdampak:** `settings.gradle.kts`, `gradle/libs.versions.toml`, `:app/src/main/AndroidManifest.xml`, konfigurasi seluruh kerangka modul.
4. **Ketergantungan:** Persetujuan PRD & penyiapan lingkungan JDK 17 + Android SDK.
5. **Risiko Teknis:** Konflik aturan *minify* R8 pada native `.so` SQLCipher / Tink (dimitigasi dengan aturan `proguard-rules.pro` resmi sejak awal).
6. **Kriteria Keberhasilan:** Proyek berhasil di-*compile* menghasilkan APK kosong bertema gelap `#070B12` tanpa kilatan putih saat dibuka dan tanpa izin `INTERNET`.
7. **Urutan Pengerjaan:** Langkah 1 (Fondasi wajib sebelum seluruh fase berikutnya).

### Phase 2 — Offline Security, Cryptography & Storage Engine
1. **Tujuan:** Mengimplementasikan jantung keamanan PAPIC Vault: hierarki kunci `DEK` 3-slot, BIP39, Argon2id, Android Keystore, SQLCipher Room Database, dan *Streaming Blob Encryption*.
2. **Pekerjaan yang Dilakukan:**
   - Implementasi `Bip39MnemonicEngine` (128-bit CSPRNG, SHA-256 4-bit checksum, kamus 2.048 kata, validator).
   - Implementasi `VaultKeyManager` (pembangkitan `DEK`, Argon2id KDF, *hardware-bound Slot PIN* dengan Android Keystore, *Slot Biometrik* `CryptoObject`, *Slot Recovery*, derivasi subkey HKDF, dan zeroisasi memori).
   - Implementasi `Proto DataStore` untuk header brankas dan penghitung *cooldown* monotonik.
   - Implementasi skema lengkap `Room + SQLCipher` (semua entitas §25.2), `FieldCryptoConverter` AES-256-GCM + AAD, serta `EncryptedAttachmentStore` (`StreamingAead`).
   - Implementasi `VaultSessionManager` (*auto-lock*, *screen-off lock*, *background grace timer*, dan *re-auth token* berumur pendek).
3. **Modul Terdampak:** `:core:crypto`, `:core:datastore`, `:core:database`, `:core:model`, unit test & instrumentation test kriptografi.
4. **Ketergantungan:** Selesai Phase 1.
5. **Risiko Teknis:** Variasi perilaku *StrongBox* vs *TEE* pada beberapa merek ponsel Android dan penyesuaian parameter memori Argon2id pada ponsel RAM kecil (dimitigasi dengan fallback otomatis `StrongBox → TEE` dan pengujian performa Argon2id).
6. **Kriteria Keberhasilan:** Seluruh unit test vektor BIP39, *key wrapping/unwrapping*, isolasi `profile_id` DAO, dan enkripsi file lulus 100%.
7. **Urutan Pengerjaan:** Langkah 2 (Paralel sebagian dengan Phase 3).

### Phase 3 — Native UI Foundation (`:core:designsystem`)
1. **Tujuan:** Menerjemahkan 100% spesifikasi `docs/design.md` (+ komponen tambahan §24.2) menjadi pustaka komponen Jetpack Compose yang siap pakai dan bebas nilai *hardcode*.
2. **Pekerjaan yang Dilakukan:**
   - Implementasi seluruh Design Tokens (`PapicColors`, `PapicGradients`, `PapicTypography` dengan font *Inter* & *JetBrains Mono* terbundel, `PapicSpacing`, `PapicShapes`, `PapicElevation`, `PapicMotion`).
   - Pembuatan kanvas dasar `PapicScaffold` (edge-to-edge, `gradient.background.hero` ter-cache dengan varian `strong/medium/subtle/none`, top bar transparan → glass saat scroll, bottom nav glass 4 tab dengan fallback solid API < 31).
   - Pembuatan seluruh komponen standar (`Primary/Secondary/Tertiary/GlassIconButton`, `FAB`, `TextInput`, `PasswordInput`, `SearchField`, `SegmentedTabs`, `FeatureCard`, `ListItem`, `Dialog` konfirmasi & destruktif, `ModalBottomSheet`, `Snackbar/Toast/Banner`, `EmptyState`).
   - Pembuatan komponen khusus keamanan (`PinKeypad`, `PinIndicatorDots`, `RecoveryWordGrid`, `SecretFieldCard`, `FamilyProfileCard`, `RecentAppsPrivacyVeil`).
3. **Modul Terdampak:** `:core:designsystem` (+ pembaruan dokumen `docs/design.md` ke v1.1.0 jika disetujui).
4. **Ketergantungan:** Selesai Phase 1.
5. **Risiko Teknis:** Penurunan *frame rate* akibat *blur* atau *radial gradient* berlapis (dimitigasi dengan `Modifier.drawWithCache` untuk gradient statis dan pembatasan ketat maks. 2 blur aktif).
6. **Kriteria Keberhasilan:** Katalog *Compose Preview* untuk seluruh komponen tampil presisi sesuai `Referensi UI.png` & `design.md`, termasuk pada skala font 200%.
7. **Urutan Pengerjaan:** Langkah 3 (Dapat dikerjakan paralel dengan Phase 2).

### Phase 4 — Onboarding & Multi-Layered Authentication Experience
1. **Tujuan:** Membangun alur pertama kali masuk yang transparan serta pengalaman pembukaan kunci harian yang cepat dan kedap celah.
2. **Pekerjaan yang Dilakukan:**
   - Layar *Welcome*, *Offline Privacy Intro*, *Security Disclaimer*, dan *5 Interactive Risk Checkboxes*.
   - Alur pembuatan profil utama, setup & konfirmasi *PIN 6-Digit*, tampilan aman *12-Word Recovery Phrase*, kuis verifikasi 4 posisi kata, dan aktivasi opsional `BiometricPrompt`.
   - Layar *Vault Unlock* (pemicu otomatis Biometrik, *PIN Keypad*, banner *cooldown*, alur *Lupa PIN via 12 Kata*, dan penanganan `KeyPermanentlyInvalidatedException`).
   - Dialog/Sheet *Re-Authentication* reusable untuk tindakan sensitif di dalam aplikasi.
3. **Modul Terdampak:** `:feature:onboarding`, `:feature:auth`, `:app` navigation root.
4. **Ketergantungan:** Selesai Phase 2 & Phase 3.
5. **Risiko Teknis:** Penanganan rotasi layar atau interupsi proses sistem di tengah tampilan 12 kata sebelum finalisasi (dimitigasi dengan penyimpanan state sementara hanya di memori `ViewModel` terproteksi dan transaksi finalisasi atomik di akhir verifikasi).
6. **Kriteria Keberhasilan:** Alur inisialisasi baru, *auto-lock*, *unlock* Biometrik/PIN, *cooldown*, dan pemulihan lupa PIN berjalan mulus dari ujung ke ujung.
7. **Urutan Pengerjaan:** Langkah 4.

### Phase 5 — Main PAPIC Vault Application (Family Profiles, Notes & 6-Category Credentials)
1. **Tujuan:** Menghadirkan seluruh fitur inti pengelolaan data keluarga, catatan pribadi, keenam kategori kredensial, kategori kustom, pencarian offline, dan lampiran terenkripsi.
2. **Pekerjaan yang Dilakukan:**
   - Layar **Beranda (Home):** Grid profil keluarga, indikator profil aktif & jumlah data, pembuatan/pengeditan/penghapusan profil terproteksi, pintasan favorit, status backup, dan pencarian cepat.
   - Modul **Personal Notes:** Daftar catatan per profil, filter kategori/tag/favorit, pengurutan, editor catatan dengan deteksi perubahan belum disimpan, dan proteksi catatan konfidensial.
   - Modul **Credential Vault:** Daftar & filter kategori, form input spesifik untuk *Identity*, *Financial*, *Account & Login* (+ Password Generator), *Crypto & Digital Wallet*, *Personal Information*, serta builder *Custom Secure Records*.
   - Layar **Detail Kredensial:** Tampilan *masked*, *re-auth* Tier-1, tombol salin dengan `EXTRA_IS_SENSITIVE` + hitung mundur *auto-clear* 30 detik, serta lampiran foto/PDF via Photo Picker / SAF + viewer *in-memory*.
3. **Modul Terdampak:** `:feature:home`, `:feature:notes`, `:feature:credentials`, `:core:database`.
4. **Ketergantungan:** Selesai Phase 4.
5. **Risiko Teknis:** Konsumsi memori saat merender pratinjau lampiran gambar resolusi tinggi atau PDF multi-halaman di memori (dimitigasi dengan *downsampling* bitmap terukur dan dekripsi per halaman via `PdfRenderer` / streaming).
6. **Kriteria Keberhasilan:** Seluruh operasi CRUD lintas profil keluarga, kategori, pencarian, penyalinan aman, dan lampiran berjalan tanpa kebocoran data antar profil.
7. **Urutan Pengerjaan:** Langkah 5.

### Phase 6 — Encrypted Offline Backup/Restore & Security Hardening
1. **Tujuan:** Menyelesaikan sistem portabilitas cadangan `.pvault` dan mengunci seluruh celah keamanan tepi (*edge-case hardening*).
2. **Pekerjaan yang Dilakukan:**
   - Implementasi `AtomicBackupExporter` & `AtomicBackupRestorer` (format `.pvault`, validasi header AAD, `manifest.json` SHA-256, mode *Fresh Restore*, *Merge*, dan *Replace* terproteksi).
   - Layar **Pengaturan Keamanan & Umum:** Ganti PIN, toggle Biometrik, rotasi *12-Word Recovery Phrase*, konfigurasi waktu *auto-lock* & *clipboard clear*, halaman baca ulang *Disclaimer*, dan *Reset Total Brankas*.
   - Audit menyeluruh `FLAG_SECURE`, *Recent Apps veil*, penghapusan log sensitif melalui aturan ProGuard/R8 (`assumenosideeffects class android.util.Log`), deteksi peringatan lingkungan *root*, dan audit ketiadaan izin jaringan.
3. **Modul Terdampak:** `:feature:backup`, `:feature:settings`, `:core:crypto`, `:app`.
4. **Ketergantungan:** Selesai Phase 5.
5. **Risiko Teknis:** Penanganan konflik penggabungan (*Merge*) ketika pengguna merestore cadangan lama ke brankas yang sudah dimodifikasi (dimitigasi dengan aturan deterministik berbasis UUID + perbandingan `updated_at` / pembuatan duplikat berlabel aman agar tidak ada data yang hilang diam-diam).
6. **Kriteria Keberhasilan:** Seluruh 9 skenario uji rusak/kompatibilitas Backup & Restore pada §20.3 tertangani dengan aman dan atomik.
7. **Urutan Pengerjaan:** Langkah 6.

### Phase 7 — Comprehensive Testing, Performance Tuning & Release Build
1. **Tujuan:** Memverifikasi kualitas fungsional, keamanan, aksesibilitas, kelancaran performa 60 fps, dan menghasilkan paket rilis native Android (`.apk` / `.aab`).
2. **Pekerjaan yang Dilakukan:**
   - Eksekusi penuh rangkaian pengujian §32 (unit, kriptografi, migrasi Room, UI Compose, aksesibilitas TalkBack & font 200%, *fuzzing* backup).
   - Pembuatan *Baseline Profiles* untuk akselerasi kompilasi AOT Jetpack Compose dan optimasi ukuran biner APK/AAB.
   - Pemeriksaan akhir daftar periksa kualitas `docs/design.md §21` & kriteria penerimaan §33, serta konfigurasi penandatanganan rilis (*Release Keystore Signing*).
3. **Modul Terdampak:** Seluruh modul proyek, skrip pengujian, konfigurasi signing Gradle.
4. **Ketergantungan:** Selesai Phase 6.
5. **Risiko Teknis:** Perbedaan perilaku OEM (Samsung One UI, Xiaomi HyperOS, Vivo/iQOO OriginOS/Funtouch) pada manajemen background dan `BiometricPrompt` (dimitigasi dengan matriks pengujian lintas versi API & OEM).
6. **Kriteria Keberhasilan:** Lulus 100% *Acceptance Criteria* AC-01 s.d. AC-07; berkas `.apk` dan `.aab` rilis tertandatangani siap dipasang dan diuji pengguna.
7. **Urutan Pengerjaan:** Langkah 7 (Penutup rilis v1.0).

---

## 35. Technical Risks

| ID | Risiko Teknis | Probabilitas | Dampak | Strategi Mitigasi |
|---|---|---|---|---|
| **TR-01** | Pengguna lupa PIN sekaligus kehilangan kertas 12 kata *Recovery Phrase* | Sedang | Kritis | Edukasi tegas di onboarding, kuis wajib 4 kata saat setup, fitur *"Verifikasi Latihan Recovery Phrase"* di Pengaturan agar pengguna dapat menguji catatannya kapan saja sementara brankas masih terbuka, dan pengingat berkala membuat backup. |
| **TR-02** | Inkompatibilitas *StrongBox* Android Keystore pada beberapa chipset | Sedang | Tinggi | Cek kapabilitas perangkat saat runtime; gunakan `setIsStrongBoxBacked(true)` hanya jika didukung dan otomatis *fallback* ke hardware-backed **TEE** standar bila melempar `StrongBoxUnavailableException`. |
| **TR-03** | Keterlambatan derivasi Argon2id (64 MiB) pada ponsel *low-end* lama (RAM ≤ 3 GB) | Rendah–Sedang | Sedang | Benchmark cepat saat inisialisasi pertama untuk memastikan durasi KDF berada di rentang ideal 250–600 ms dan menyimpan parameter KDF (`m`, `t`, `p`) secara eksplisit di dalam header DataStore & berkas `.pvault` agar tetap kompatibel saat dipindah ke ponsel baru. |
| **TR-04** | Ukuran berkas `.pvault` membengkak akibat foto KTP resolusi kamera 50 MP | Sedang | Sedang | Sediakan kompresi cerdas opsional *in-memory* (mis. maks. dimensi 2048 px kualitas tinggi yang tetap tajam untuk dokumen cetak) sebelum dienkripsi, disertai batas tegas 15 MB per file. |
| **TR-05** | Lingkungan PC pengembangan lokal saat ini belum memiliki JDK & Android SDK | Pasti (Terverifikasi Audit) | Tinggi (Blokir Build) | Menyiapkan instalasi JDK 17 + Android Studio / Android SDK Command-line Tools pada Fase 1 sebelum eksekusi build dimulai. |

---

## 36. Open Questions & Decisions (Menunggu Persetujuan Pemilik Produk)

Daftar keputusan strategis berikut dikelompokkan berdasarkan prioritas disertai rekomendasi profesional agar pemilik produk dapat memberikan persetujuan (*sign-off*) dengan cepat sebelum memasuki tahap implementasi:

### Prioritas 1 — Arsitektur Proyek & Lingkungan Pengembangan
1. **D-01: Penempatan Struktur Proyek Native Android di Repository**
   - *Konteks:* Saat ini root folder `d:\Backup\papic-vault` berisi source code web React + Vite.
   - *Rekomendasi:* Pindahkan kode web lama ke subfolder arsip `/legacy-web` (atau branch git terpisah `archive/web-prototype`) pada awal Fase Implementasi nanti, lalu jadikan root proyek sebagai proyek **Native Android (Kotlin + Jetpack Compose)** murni.
   - *Alasan:* Menjaga workspace bersih, standar untuk Android Studio/Gradle, dan mencegah tercampurnya konfigurasi Node.js lama dengan modul Android baru.
2. **D-02: Migrasi Data dari Prototipe Web Lama**
   - *Konteks:* Aplikasi web lama menggunakan Supabase dan format ekspor JSON v5/v7.
   - *Rekomendasi:* **Mulai bersih (*Clean Slate*) hanya mendukung format `.pvault` baru**, kecuali Anda sudah memiliki data nyata pribadi di akun Supabase lama yang ingin diimpor satu kali (jika ada, dapat ditambahkan fitur kecil *"Impor JSON Lama"* satu arah).
   - *Alasan:* Audit menunjukkan fitur ekspor web lama memiliki bug pada *payload* non-password, sehingga tidak membebani kode baru dengan kompatibilitas format lama jauh lebih bersih jika belum ada data produksi.

### Prioritas 2 — Kebijakan Keamanan & Family Vault
3. **D-03: Model Proteksi Antar-Profil Keluarga**
   - *Rekomendasi:* Gunakan **1 PIN Utama + Biometrik pemilik perangkat** untuk membuka brankas dan **1 set 12-Word Recovery Phrase** untuk seluruh keluarga, ditambah **opsi toggle opsional per profil ("Kunci Profil dengan Re-Auth")** bagi profil yang ingin dilindungi ekstra saat layar ponsel sedang ditunjukkan ke orang lain.
   - *Alasan:* Menyeimbangkan kemudahan pengelolaan keluarga (hanya menjaga 1 kertas 12 kata & 1 file backup) dengan privasi ekstra saat dibutuhkan.
4. **D-04: Bahasa Daftar Kata 12-Word Recovery Phrase (BIP39)**
   - *Rekomendasi:* Gunakan **Wordlist BIP39 Standar Bahasa Inggris Resmi (2.048 kata)** (sama seperti di `wordlist.js` saat ini dan seluruh *hardware wallet* kripto), sementara seluruh instruksi UI tetap berbahasa Indonesia.
   - *Alasan:* Wordlist Inggris BIP39 memiliki sifat unik 4 huruf pertama tiap kata selalu berbeda, meminimalkan kesalahan baca tulisan tangan dan sudah teruji secara global.
5. **D-05: Kebijakan Percobaan PIN Gagal Maksimal (Hanya Cooldown vs Opsi Auto-Wipe)**
   - *Rekomendasi:* Gunakan **Exponential Cooldown bertingkat tanpa penghapusan data otomatis (No Auto-Wipe)** secara default (atau jadikan *Auto-Wipe setelah 20× gagal* sebagai fitur *opt-in* yang mati secara default).
   - *Alasan:* Pada aplikasi keluarga, anak kecil yang tidak sengaja memainkan layar kunci ponsel bisa memicu 10–15 kali salah tekan; *exponential cooldown* + kunci hardware Android Keystore sudah melindungi dari *brute-force* tanpa risiko menghapus data berharga keluarga secara tidak sengaja.

### Prioritas 3 — Cakupan Fitur v1.0 & Pembaruan `design.md`
6. **D-06: Cakupan Lampiran Dokumen/Foto (`REQ-008`) pada Rilis v1.0**
   - *Rekomendasi:* **Sertakan pada v1.0** dengan batas maksimal 15 MB per file (JPG/PNG/WEBP/PDF) menggunakan pemilih berkas sistem Android (tanpa fitur kamera internal kustom pada v1.0).
   - *Alasan:* Menyimpan scan KTP, KK, atau Paspor bersama data teksnya sangat bernilai tinggi bagi konsep *Family Vault*, sementara penggunaan Photo Picker/SAF menjaga izin aplikasi tetap minimal.
7. **D-07: Izin Pembaruan `docs/design.md` ke Versi 1.1.0**
   - *Konteks:* Terdapat 6 kelompok komponen spesifik brankas (PIN Keypad, 12-Word Grid, Secret Field Row, Family Profile Card, Lock/Cooldown Screen, Privacy Veil) yang diidentifikasi pada §24.2.
   - *Rekomendasi:* Setujui pembaruan `docs/design.md` ke **v1.1.0** pada langkah persiapan sebelum penulisan kode UI dimulai agar SSOT desain mencakup seluruh komponen keamanan baru secara resmi.

---

*Akhir Dokumen — Product Requirements Document (PRD) PAPIC Vault v1.0.0*
