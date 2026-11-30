# PAPIC Vault — Native Android Design System

> **Versi:** 1.1.0 · **Status:** Aktif · **Platform target:** Android (Native — Kotlin & Jetpack Compose) · **Bahasa dokumen:** Indonesia
> **Dokumen ini adalah Single Source of Truth (SSOT) untuk seluruh keputusan desain UI/UX PAPIC Vault.**

---

## Daftar Isi

1. [Design System Overview](#1-design-system-overview)
2. [Design Philosophy](#2-design-philosophy)
3. [Visual Identity](#3-visual-identity)
4. [Color System](#4-color-system)
5. [Gradient & Lighting System](#5-gradient--lighting-system)
6. [Typography System](#6-typography-system)
7. [Spacing & Layout](#7-spacing--layout)
8. [Shape & Radius](#8-shape--radius)
9. [Surface & Elevation](#9-surface--elevation)
10. [Component Design Standards](#10-component-design-standards)
11. [Modal & Dialog System](#11-modal--dialog-system)
12. [Notification & Feedback System](#12-notification--feedback-system)
13. [Iconography](#13-iconography)
14. [Motion & Animation](#14-motion--animation)
15. [Navigation & Android Interaction](#15-navigation--android-interaction)
16. [Responsive & Adaptive Layout](#16-responsive--adaptive-layout)
17. [Accessibility](#17-accessibility)
18. [Design Tokens](#18-design-tokens)
19. [Android Native Implementation Guidelines](#19-android-native-implementation-guidelines)
20. [Design Consistency Rules](#20-design-consistency-rules)
21. [Quality Control & Design Checklist](#21-quality-control--design-checklist)

---

## 1. Design System Overview

### 1.1 Tujuan
Dokumen ini mendefinisikan standar visual dan interaksi untuk konversi PAPIC Vault dari Web App menjadi Native Android App. Seluruh nilai bersifat konkret (HEX, dp, sp, ms) dan dapat diterapkan pada Jetpack Compose maupun XML/View.

### 1.2 Sumber Visual
Referensi: mockup mobile UI gelap premium (layar *Home*, *Queue*, *Today*, *Team*, *Resume*, *Remaining Time*). Yang diekstrak dari referensi adalah **prinsip**, bukan struktur fitur atau konten:

| Karakteristik referensi | Diterjemahkan menjadi |
|---|---|
| Latar hitam–navy dengan cahaya biru-abu dari atas | `gradient.background.hero` (§5) |
| Kartu translusen gelap, menyatu dengan latar | `surface.card` = putih α 5–7% + border α 8–12% (§9) |
| Tombol utama putih solid dengan teks gelap | `button.primary` fill `#FFFFFF` (§10) |
| Tombol sekunder gelap dengan outline halus | `button.secondary` (§10) |
| Tombol kembali persegi membulat bergaya kaca | `icon-button.glass` 44 dp (§10) |
| Bottom nav 4 item, ikon + label, aktif = filled putih | `navigation-bar` (§15) |
| Status berwarna kecil (hijau/oranye/merah/biru) pada chip | `chip.status` (§10) |
| Judul besar, ringan, bernapas lapang | Typography `display` / `headline` (§6) |
| Kartu bertab ikon di sudut kiri atas | `card.feature` (§10.13) |
| Tipografi angka besar (jam, nominal) | `typography.numeric.*` (§6) |

### 1.3 Status Audit Proyek (TERKONFIRMASI — v1.1.0)

> Audit menyeluruh codebase dan penyusunan `docs/PRD.md` telah selesai dilakukan. Seluruh butir konfirmasi awal telah ditetapkan sebagai dasar implementasi Native Android 100% Offline:

| # | Item yang dikonfirmasi | Keputusan Final | Status |
|---|---|---|---|
| A1 | Daftar halaman & fitur final | Onboarding Privasi, Unlock (PIN/Biometrik), Recovery 12 Kata, Beranda (Family Profiles), Kredensial (6 Kategori + Kustom), Catatan, Pencarian, Backup/Restore `.pvault`, Pengaturan Keamanan | ✓ Terkonfirmasi |
| A2 | Jumlah destinasi navigasi utama | **4 item Bottom Navigation**: Beranda, Kredensial, Catatan, Pengaturan | ✓ Terkonfirmasi |
| A3 | Apakah ada tabel data lebar | Tabel web dihapus; dikonversi ke *List Item* 2 baris (72 dp) & *Feature Card* | ✓ Terkonfirmasi |
| A4 | Pola autentikasi (PIN, biometrik, recovery) | PIN 6-Digit + Native `BiometricPrompt` + 12-Word BIP39 Recovery; `FLAG_SECURE` wajib aktif default | ✓ Terkonfirmasi |
| A5 | Tipe file/lampiran yang didukung | Foto (`JPG`, `PNG`, `WEBP`) & `PDF` maks. 15 MB via Photo Picker / SAF (terenkripsi lokal) | ✓ Terkonfirmasi |
| A6 | Aksi destruktif (hapus, reset, replace) | Dialog destruktif §11.2 + re-auth & ketik konfirmasi untuk profil/reset/replace | ✓ Terkonfirmasi |
| A7 | Teknologi Android (Compose / XML) | **Kotlin + Jetpack Compose** dengan modul `:core:designsystem` | ✓ Terkonfirmasi |
| A8 | Mode terang (light) dibutuhkan? | **Tidak — Dark-Only** (`#070B12`), matikan dynamic color | ✓ Terkonfirmasi |
| A9 | Dukungan tablet/foldable | Prioritas ponsel (*Compact*); adaptif *Navigation Rail* untuk layar ≥ 600 dp (§16) | ✓ Terkonfirmasi |

---

## 2. Design Philosophy

### 2.1 Prinsip Utama
1. **Quiet confidence** — antarmuka tenang, gelap, berwibawa. Aplikasi *vault* harus terasa aman dan tepercaya.
2. **Content over chrome** — informasi adalah fokus; permukaan dan efek hanya mendukung.
3. **Light as hierarchy** — cahaya (gradient) menuntun mata dari atas (judul) ke bawah (aksi). Area terang = konteks/judul; area gelap = konten padat.
4. **One strong action** — satu layar, satu aksi utama (tombol putih solid).
5. **Native first** — perilaku mengikuti Android modern (predictive back, edge-to-edge, ripple/feedback, IME insets), tampilan mengikuti identitas PAPIC Vault.
6. **Token or nothing** — tidak ada nilai desain di luar token.

### 2.2 Visual Hierarchy (urutan perhatian)
| Level | Elemen | Cara penekanan |
|---|---|---|
| 1 | Judul layar / angka kunci | Ukuran besar, `text.primary`, di zona cahaya |
| 2 | Aksi utama | Fill putih solid, kontras tertinggi |
| 3 | Konten kartu | `text.primary` + `text.secondary` |
| 4 | Metadata, label | `text.tertiary`, ukuran kecil |
| 5 | Dekorasi (border, glow) | Opasitas rendah, tidak pernah membawa informasi |

### 2.3 Ruang Kosong
- Komposisi **lapang**: minimal `spacing.6` (24 dp) antar section, `spacing.4` (16 dp) antar kartu.
- Zona hero (di bawah top bar) menyisakan ruang napas minimal 24 dp sebelum konten pertama.
- Maksimal **1 hero statement** per layar (judul besar).
- Jangan mengisi ruang kosong hanya karena ada ruang.

### 2.4 Kesederhanaan & Keterbacaan
- Maksimal **3 level tipografi** terlihat per kartu.
- Maksimal **1 warna aksen status** menonjol per baris/list item.
- Teks berukuran minimum 12 sp, teks isi 14–16 sp.

### 2.5 Batas Efek Visual (Effect Budget)
| Efek | Batas per layar |
|---|---|
| Atmospheric gradient hero | 1 (di latar halaman) |
| Glass blur nyata (`blur ≥ 16 dp`) | Maks. 2 elemen terlihat bersamaan |
| Glow berwarna | Maks. 1 (hanya status/fokus) |
| Gradient pada komponen | Hanya kartu fitur & fill hero; **bukan** tombol, chip, input |
| Shadow tebal | Hanya modal & bottom sheet |

---

## 3. Visual Identity

### 3.1 Karakter
**Dark · Atmospheric · Precise · Calm.** Seperti ruangan gelap dengan satu sumber cahaya lembut dari atas.

### 3.2 Atmosfer
- Latar: hitam kebiruan (`#070B12`) dengan "kabut cahaya" steel-blue dari tepi atas.
- Permukaan: panel gelap translusen yang tampak mengambang di atas latar, bukan kotak solid.
- Aksen: hampir monokrom (putih/abu-biru); warna jenuh hanya untuk status.

### 3.3 Aksen Terbatas
- **Aksi utama = putih.** Bukan biru, bukan gradient.
- **Biru (`#6FA8FF`)** hanya untuk fokus, link, dan elemen interaktif aktif.
- **Hijau/Oranye/Merah** hanya untuk status semantik.

### 3.4 Tema
PAPIC Vault **dark-only** pada v1.0. Status bar/navigation bar menggunakan ikon terang. Mode terang bukan bagian dari standar ini (keputusan A8).

---

## 4. Color System

### 4.1 Background
| Token | HEX | Fungsi | Aturan |
|---|---|---|---|
| `color.background.primary` | `#070B12` | Dasar semua layar | Selalu lapisan paling bawah |
| `color.background.secondary` | `#0B111B` | Area scroll bawah, section kontras | Boleh dipakai untuk pemisahan blok |
| `color.background.elevated` | `#101826` | Lapisan di atas background (sheet, panel) | Dipakai bila translusen tidak memungkinkan |

### 4.2 Surface
| Token | Nilai | Fungsi |
|---|---|---|
| `color.surface.primary` | `#111A27` | Surface solid utama (fallback glass) |
| `color.surface.secondary` | `#162030` | Surface bersarang (kartu dalam kartu, baris terpilih) |
| `color.surface.card` | `#FFFFFF` α 0.05 (`#0DFFFFFF`) | Kartu default di atas gradient |
| `color.surface.card-strong` | `#FFFFFF` α 0.08 (`#14FFFFFF`) | Kartu interaktif / dipilih |
| `color.surface.modal` | `#0F1724` α 0.96 | Dialog & bottom sheet |
| `color.surface.input` | `#FFFFFF` α 0.06 (`#0FFFFFFF`) | Field input |
| `color.surface.glass` | `#1A2434` α 0.60 | Top bar/nav bar translusen (dengan blur) |
| `color.surface.inverse` | `#FFFFFF` | Tombol primer, snackbar inverse |

### 4.3 Text
| Token | HEX | Kontras vs `#0B111B` | Fungsi |
|---|---|---|---|
| `color.text.primary` | `#F5F7FA` | ≈ 17:1 | Judul, nilai penting, teks isi utama |
| `color.text.secondary` | `#A9B4C2` | ≈ 8.5:1 | Subjudul, deskripsi |
| `color.text.tertiary` | `#7C8898` | ≈ 5.2:1 | Metadata, caption, placeholder |
| `color.text.disabled` | `#4F5B6B` | ≈ 2.6:1 (dikecualikan WCAG) | Hanya komponen disabled |
| `color.text.on-inverse` | `#0B111B` | ≈ 18:1 | Teks di atas tombol putih |
| `color.text.link` | `#8DBBFF` | ≈ 9:1 | Link & aksi teks |

### 4.4 Accent & Interactive
| Token | HEX | Fungsi | Aturan |
|---|---|---|---|
| `color.accent.primary` | `#FFFFFF` | Fill aksi utama, indikator aktif nav | Hanya 1 per layar sebagai tombol |
| `color.accent.secondary` | `#8EA6C1` | Ikon aktif sekunder, highlight lembut | Tidak untuk teks kecil |
| `color.interactive.focus` | `#6FA8FF` | Cincin fokus, caret, progress, switch on | Satu-satunya biru jenuh |
| `color.interactive.pressed` | `#FFFFFF` α 0.10 | Overlay pressed pada surface gelap | Ripple/state layer |
| `color.interactive.hover` | `#FFFFFF` α 0.06 | Hover (keyboard/mouse/tablet) | — |
| `color.interactive.selected` | `#6FA8FF` α 0.16 | Latar item terpilih | — |

### 4.5 Border & Divider
| Token | Nilai | Fungsi |
|---|---|---|
| `color.border.subtle` | `#FFFFFF` α 0.08 | Border kartu default |
| `color.border.default` | `#FFFFFF` α 0.12 | Border input, tombol sekunder |
| `color.border.strong` | `#FFFFFF` α 0.20 | Hover/pressed outline, dashed container |
| `color.border.focus` | `#6FA8FF` | Fokus (2 dp) |
| `color.divider` | `#FFFFFF` α 0.06 | Pemisah list |
| `color.border.highlight` | `#FFFFFF` α 0.16 (top edge) | Highlight tepi atas kartu (§9) |

### 4.6 Semantic
| Status | Solid (ikon/teks) | Container (latar) | Border | Teks di container |
|---|---|---|---|---|
| Success | `#34D17A` | `#34D17A` α 0.14 | α 0.32 | `#7BE8A8` |
| Warning | `#F5A524` | `#F5A524` α 0.14 | α 0.32 | `#FFC766` |
| Error | `#FF5C5C` | `#FF5C5C` α 0.14 | α 0.32 | `#FF8F8F` |
| Info | `#5B9DFF` | `#5B9DFF` α 0.14 | α 0.32 | `#8DBBFF` |

Token: `color.success.main`, `color.success.container`, `color.success.on-container`, dst.

### 4.7 Aturan Penggunaan Warna
1. Semua warna berasal dari tabel ini. Tidak ada HEX di luar token.
2. Status **tidak boleh hanya warna** — selalu sertakan ikon atau label (§17).
3. Teks `tertiary` tidak boleh dipakai di atas area gradient terang (zona `glow`); gunakan `secondary` atau `primary`.
4. Merah hanya untuk error & aksi destruktif. Hijau hanya untuk sukses/valid.
5. Jangan menumpuk dua container semantik.

---

## 5. Gradient & Lighting System

### 5.1 Model Pencahayaan
- **Satu sumber cahaya utama**: lembut, tersebar, berada **di atas layar**, sedikit ke kiri dari tengah (titik fokus `x = 40%`, `y = −8%`), berwarna steel-blue.
- Cahaya **meredup ke bawah** hingga hitam-navy pada ±60% tinggi layar.
- **Ambient fill** sangat redup dari sudut kanan bawah untuk mencegah dasar terasa "mati".
- Tidak ada cahaya berwarna lain (tidak ada ungu/pink/neon).

### 5.2 Gradient Tokens

| Token | Tipe | Spesifikasi |
|---|---|---|
| `gradient.background.hero` | Radial + linear (stack) | Lihat §5.3 |
| `gradient.background.base` | Linear vertikal | `#0B111B` (0%) → `#070B12` (100%) |
| `gradient.header.glow` | Radial | Center (40%, −8%), radius 110% lebar layar; stops: `#8FA3B8` α0.55 @0% → `#52667F` α0.38 @30% → `#243247` α0.22 @60% → `#070B12` α0 @100% |
| `gradient.ambient.bottom` | Radial | Center (100%, 105%), radius 70% lebar; `#2A3D57` α0.18 @0% → α0 @100% |
| `gradient.card.feature` | Linear 160° | `#FFFFFF` α0.09 @0% → `#FFFFFF` α0.03 @100% |
| `gradient.card.sheen` | Linear 180° (overlay atas kartu) | `#FFFFFF` α0.10 @0% → α0 @40% |
| `gradient.glass.nav` | Linear 180° | `#1A2434` α0.55 @0% → `#0B111B` α0.85 @100% |
| `gradient.scrim.bottom` | Linear 180° | `#070B12` α0 @0% → `#070B12` α0.92 @100% (di atas konten scroll, di bawah tombol/nav) |
| `gradient.scrim.top` | Linear 180° | `#070B12` α0.85 @0% → α0 @100% (di bawah status bar saat scroll) |

### 5.3 Spesifikasi `gradient.background.hero` (bertumpuk dari bawah ke atas)
1. **Base** fill `color.background.primary` `#070B12`.
2. **Vertical base** `gradient.background.base`.
3. **Header glow** `gradient.header.glow`, tinggi area **58% tinggi layar** (min 420 dp), di-clip dari atas (menyatu hingga `y = 0`, termasuk di bawah status bar karena edge-to-edge).
4. **Ambient bottom** `gradient.ambient.bottom`.
5. **Noise opsional** (grain α 0.02) — dilarang jika memengaruhi performa; default **tanpa noise**.

Intensitas halaman berdasarkan jenis layar:

| Varian | Glow multiplier (alpha stop) | Pemakaian |
|---|---|---|
| `hero.strong` | ×1.0 | Home/dashboard, layar dengan judul besar |
| `hero.medium` | ×0.75 | Layar detail/daftar |
| `hero.subtle` | ×0.5 | Form panjang, pengaturan, layar padat teks |
| `hero.none` | — | Dialog penuh layar, mode fokus kamera/pemindai |

### 5.4 Teknik
- **Radial gradient**: untuk sumber cahaya (header glow, ambient). Wajib menggunakan stop dengan alpha menurun halus; hindari lebih dari 4 stop.
- **Linear gradient**: untuk lapisan kartu, scrim, nav glass. Sudut diizinkan hanya: 160°, 180°.
- **Transisi warna**: interpolasi di ruang sRGB dengan alpha pre-multiplied; hindari banding dengan dithering (Compose: `Brush` standar; XML: gradient drawable + `dither=true`).
- **Banding**: jika terlihat, tambahkan noise α 0.015–0.02 pada layer glow saja.

### 5.5 Highlight & Glow
| Efek | Spesifikasi | Dipakai pada |
|---|---|---|
| Top-edge highlight | Garis 1 dp, `#FFFFFF` α0.16 → α0 ke tepi bawah (§9.5) | Kartu, modal, nav glass |
| Inner highlight | Inset 1 dp `#FFFFFF` α0.04 | Kartu `card.strong` |
| Focus glow | `#6FA8FF` α0.35, blur 12 dp, spread 0 | Input fokus, tombol fokus keyboard |
| Status glow | Warna status α0.25, blur 10 dp | Maks. 1 per layar; indikator live/critical |

### 5.6 Aturan Keterbacaan (WAJIB)
1. Teks di zona glow terang wajib `text.primary`/`text.secondary` dan menghasilkan kontras ≥ 4.5:1 (periksa pada titik terang gradient, ≈ `#52667F`).
2. Pada titik terang `#8FA3B8` (hanya di tepi atas, tinggi ≤ 120 dp di bawah status bar), **hanya** elemen glass/ikon berukuran besar; teks 14 sp ke bawah tidak boleh berada di sana tanpa scrim.
3. Konten padat (list, form) mulai di bawah zona glow atau di dalam kartu `surface.card` yang menurunkan luminansi.
4. Dilarang menaruh gradient di belakang teks tubuh panjang tanpa surface.
5. Dilarang gradient pada: tombol, chip, input, tab, switch, snackbar.

### 5.7 Contoh Nilai (ilustrasi, bukan kode aplikasi)
```
Header glow  : radial, center(0.40w, -0.08h), r = 1.10w
               #8FA3B8@55% → #52667F@38% (30%) → #243247@22% (60%) → #070B12@0% (100%)
Feature card : linear 160°, #FFFFFF@9% → #FFFFFF@3%
```

---

## 6. Typography System

### 6.1 Font Family
| Peran | Font | Fallback |
|---|---|---|
| **Utama (UI)** | **Inter** (variable, wght 400–700) | Roboto Flex → Roboto → system sans-serif |
| **Numerik** | Inter dengan fitur `tnum` (tabular), `ss01` opsional | Roboto Mono tidak dipakai kecuali kode |
| **Monospace (kode/ID/token)** | JetBrains Mono / Roboto Mono | monospace |

Bundling font di aplikasi (jangan bergantung pada font sistem agar konsisten).

### 6.2 Font Weight
| Token | Nilai | Penggunaan |
|---|---|---|
| `weight.regular` | 400 | Teks isi, subjudul ringan hero |
| `weight.medium` | 500 | Label, metadata penting, tab |
| `weight.semibold` | 600 | Judul, tombol, angka |
| `weight.bold` | 700 | Hanya angka numerik display besar bila perlu |

### 6.3 Skala Tipografi

| Token | Ukuran (sp) | Weight | Line height (sp) | Letter spacing (sp) | Penggunaan |
|---|---|---|---|---|---|
| `typography.display.large` | 40 | 500 | 46 | −1.0 | Hero statement (maks. 3 baris) |
| `typography.display.medium` | 32 | 500 | 38 | −0.8 | Hero sekunder |
| `typography.heading.large` | 28 | 600 | 34 | −0.5 | Judul layar |
| `typography.heading.medium` | 22 | 600 | 28 | −0.3 | Judul section |
| `typography.heading.small` | 18 | 600 | 24 | −0.2 | Judul kartu, dialog |
| `typography.subheading` | 16 | 500 | 22 | −0.1 | Subjudul, nama item list |
| `typography.body.large` | 16 | 400 | 24 | 0 | Teks isi utama |
| `typography.body.medium` | 14 | 400 | 20 | 0.05 | Teks isi sekunder, deskripsi |
| `typography.body.small` | 13 | 400 | 18 | 0.1 | Deskripsi kartu padat |
| `typography.label.large` | 14 | 500 | 20 | 0.1 | Label tombol sekunder, tab, form label |
| `typography.label.medium` | 12 | 500 | 16 | 0.3 | Chip, badge, label nav |
| `typography.label.small` | 11 | 500 | 14 | 0.4 | Label nav bawah, badge kecil (min mutlak) |
| `typography.button.large` | 16 | 600 | 20 | 0 | Tombol utama/sekunder |
| `typography.button.small` | 14 | 600 | 18 | 0.1 | Tombol kecil, tombol aksi di list |
| `typography.input.text` | 16 | 400 | 24 | 0 | Teks yang diketik pengguna |
| `typography.input.label` | 12 | 500 | 16 | 0.3 | Floating/label atas |
| `typography.input.helper` | 12 | 400 | 16 | 0.2 | Teks bantu/error |
| `typography.caption` | 12 | 400 | 16 | 0.2 | Keterangan, timestamp |
| `typography.metadata` | 12 | 400 | 16 | 0.2 | Meta (tanggal, ukuran file) — warna `tertiary` |
| `typography.numeric.display` | 56 | 500 | 60 | −1.5 | Angka hero (timer, saldo) — `tnum` |
| `typography.numeric.large` | 32 | 600 | 38 | −0.8 | Nilai kunci pada kartu — `tnum` |
| `typography.numeric.medium` | 20 | 600 | 24 | −0.3 | Angka list — `tnum` |

### 6.4 Aturan
1. Semua ukuran dalam **sp**; layout kritis harus tetap utuh pada skala font 200% (§17).
2. **Tidak ada ukuran font di luar tabel** tanpa persetujuan via §20.
3. Teks isi min 14 sp; metadata min 12 sp; `label.small` 11 sp hanya untuk label nav.
4. Hirarki dengan **weight + warna**, bukan ukuran acak.
5. Judul `display` memakai `text.primary` dengan weight ringan–medium (500) agar terasa elegan, tidak berat.
6. Panjang baris ideal: 40–60 karakter di ponsel; teks panjang berada di dalam kartu.
7. Angka dalam kolom/timer wajib `tabular-nums`.
8. Tidak ada teks seluruhnya kapital, kecuali label ≤ 3 kata (opsional, `letterSpacing +0.6`).
9. Truncation: judul maks. 2 baris (ellipsis akhir), metadata 1 baris.

---

## 7. Spacing & Layout

### 7.1 Basis & Skala (grid 4 dp)
| Token | dp | Pemakaian utama |
|---|---|---|
| `spacing.0` | 0 | — |
| `spacing.0_5` | 2 | Celah mikro ikon–teks |
| `spacing.1` | 4 | Celah terkecil, ikon–label rapat |
| `spacing.2` | 8 | Antar elemen berkaitan |
| `spacing.3` | 12 | Padding chip/baris kecil |
| `spacing.4` | 16 | Antar kartu, padding dasar |
| `spacing.5` | 20 | **Screen padding horizontal (compact)** |
| `spacing.6` | 24 | Padding kartu besar, antar section kecil |
| `spacing.8` | 32 | Antar section |
| `spacing.10` | 40 | Ruang hero |
| `spacing.12` | 48 | Ruang besar/empty state |
| `spacing.16` | 64 | Jarak maksimal antar blok |

### 7.2 Aturan Layout
| Aspek | Nilai |
|---|---|
| Screen padding horizontal (compact < 600 dp) | **20 dp** |
| Screen padding horizontal (medium 600–839 dp) | 32 dp |
| Screen padding horizontal (expanded ≥ 840 dp) | 40 dp |
| Jarak top bar → judul hero | 16 dp |
| Jarak judul hero → konten pertama | 24 dp |
| Spacing antar section | 32 dp |
| Spacing antar kartu (vertikal & horizontal) | 12 dp (grid kartu), 16 dp (list kartu) |
| Padding kartu standar | 16 dp; kartu hero/besar 20 dp |
| Padding dalam list item | 16 dp horizontal × 14 dp vertikal |
| Spacing ikon–teks dalam tombol | 8 dp |
| Spacing form: antar field | 16 dp; antar grup form 24 dp |
| Label–field | 8 dp |
| Field–helper text | 6 dp |
| Jarak bawah konten terakhir ke nav bar | 24 dp + inset |
| Jarak konten ke tombol sticky bawah | 16 dp |
| Tinggi top app bar | 56 dp (+ status bar inset) |
| Tinggi bottom navigation | 72 dp (+ nav bar inset) |

### 7.3 Alignment
- Alignment standar: **kiri** (start). Pusat hanya untuk empty state, timer, dan ilustrasi.
- Semua konten sejajar pada garis screen padding yang sama; kartu full-bleed tidak diizinkan kecuali media.
- Teks dan ikon dalam satu baris disejajarkan pada **tengah vertikal**; teks multi-baris sejajar **atas** dengan ikon.
- Dukung RTL (`start/end`, bukan `left/right`).

### 7.4 Density
Kepadatan default **comfortable**. Mode `compact` (padding vertikal list −4 dp) hanya untuk daftar > 50 item dan harus tetap menjaga touch target 48 dp.

### 7.5 Edge-to-Edge, Safe Area, System Bars
1. Wajib **edge-to-edge**: gradient hero digambar di belakang status bar & navigation bar.
2. Konten mengonsumsi `WindowInsets.systemBars` + `displayCutout`; elemen interaktif tidak boleh di area cutout/gesture.
3. Status bar: transparan, ikon terang (`isAppearanceLightStatusBars = false`).
4. Navigation bar: transparan (gesture nav) atau `#070B12` solid α 0.9 (3-button nav); ikon terang.
5. Konten scroll menggunakan `gradient.scrim.top` di bawah status bar untuk mencegah tumpang tindih teks.
6. Saat keyboard (IME) muncul: konten yang fokus harus scroll ke atas IME (`imePadding`/`adjustResize`); tombol sticky naik bersama IME.

---

## 8. Shape & Radius

### 8.1 Skala Radius
| Token | dp | Pemakaian |
|---|---|---|
| `radius.none` | 0 | — |
| `radius.xs` | 8 | Chip kecil, badge persegi, tooltip |
| `radius.sm` | 12 | Icon container, tombol kecil, avatar persegi |
| `radius.md` | 16 | **Tombol, input, snackbar, list item terpilih** |
| `radius.lg` | 20 | **Kartu**, panel |
| `radius.xl` | 28 | **Dialog, bottom sheet (sudut atas)** |
| `radius.pill` | 999 | Chip, badge numerik, switch, progress, tab indikator |
| `radius.circle` | 50% | Avatar bulat, FAB, ikon tombol bulat |

### 8.2 Radius per Komponen
| Komponen | Token | dp |
|---|---|---|
| Card | `radius.lg` | 20 |
| Nested card | `radius.md` | 16 |
| Button | `radius.md` | 16 |
| Small button | `radius.sm` | 12 |
| Icon button glass | `radius.sm` | 12 (container 44 dp) |
| Input | `radius.md` | 16 |
| Dialog | `radius.xl` | 28 |
| Bottom sheet | `radius.xl` | 28 (top only) |
| Modal fullscreen | `radius.none` | 0 |
| Icon container (40 dp) | `radius.sm` | 12 |
| Avatar | `radius.circle` / `radius.sm` | 50% / 12 |
| Chip, Badge | `radius.pill` | 999 |
| Snackbar | `radius.md` | 16 |
| Tooltip | `radius.xs` | 8 |
| Context menu | `radius.md` | 16 |
| Bottom nav (container) | `radius.none` (full-width) | 0 |

> **Aturan konsentrisitas**: radius dalam = radius luar − padding (min 8). Kartu 20 dp dengan padding 16 dp → elemen dalam max `radius.xs`/`sm`.

### 8.3 Border & Divider
| Token | dp |
|---|---|
| `border.hairline` | 0.5 (hanya divider di layar density tinggi; fallback 1) |
| `border.thin` | 1 (default kartu, input, tombol sekunder) |
| `border.medium` | 1.5 (state error input, dashed container) |
| `border.thick` | 2 (fokus ring) |
| `divider.thickness` | 1 |

### 8.4 Ukuran Komponen & Touch Target
| Komponen | Tinggi/ukuran (dp) |
|---|---|
| Minimum touch target | **48 × 48** (visual boleh lebih kecil, hit area 48) |
| Button large | 52 |
| Button medium | 44 |
| Button small | 36 (hit area 48) |
| Icon button glass | 44 |
| FAB | 56 (extended: 56 tinggi) |
| Input | 56 |
| Search field | 48 |
| List item (1 baris) | 56 |
| List item (2 baris) | 72 |
| Tab bar | 48 |
| Chip | 32 |
| Badge dot | 8 |
| Badge numerik | 20 tinggi, min lebar 20 |
| Avatar S/M/L/XL | 32 / 40 / 56 / 96 |
| Switch | 52 × 32 (thumb 24) |
| Checkbox / Radio | 24 (hit area 48) |
| Progress linear | 4 (tebal), 8 (tebal besar) |
| Drag handle sheet | 36 × 4 |

### 8.4.1 Proporsi Ikon & Ilustrasi
- Ikon dalam icon container: ikon 20 dp di container 40 dp (rasio 1:2).
- Ikon ilustratif empty state: 96–120 dp, stroke 1.5 dp, warna `accent.secondary`/`text.tertiary`.
- Ilustrasi tidak boleh berwarna jenuh; monokrom steel-blue.

---

## 9. Surface & Elevation

### 9.1 Lapisan (Layering, dari bawah)
| Layer | Konten | Token |
|---|---|---|
| L0 | Background + gradient hero | `background.primary` + `gradient.background.hero` |
| L1 | Kartu/list (translusen) | `surface.card` |
| L2 | Kartu aktif/selected, input | `surface.card-strong` / `surface.input` |
| L3 | Top bar & nav glass (sticky) | `surface.glass` + blur |
| L4 | Bottom sheet, menu | `surface.modal` |
| L5 | Dialog, snackbar | `surface.modal` + shadow |
| L6 | Scrim | `scrim` α 0.64 |

### 9.2 Teknik Permukaan
| Teknik | Spesifikasi | Gunakan | Hindari |
|---|---|---|---|
| **Flat** | Fill solid `surface.primary`, tanpa shadow | Layar padat, list panjang, form | — |
| **Translucent** | `surface.card` α 0.05, border subtle | Kartu di atas gradient (default) | Di atas area putih/terang |
| **Elevated** | `surface.primary` + shadow tier | Sheet, dialog, menu | Kartu list biasa |
| **Glass (blur)** | `surface.glass` + blur 24 dp + border highlight | Top bar sticky, bottom nav, tombol kembali, 1 kartu hero | Seluruh kartu list, konten teks panjang |

### 9.3 Spesifikasi Glass
| Parameter | Nilai |
|---|---|
| Blur radius | **24 dp** (min 16 dp) |
| Tint | `#1A2434` α 0.60 |
| Border | 1 dp `#FFFFFF` α 0.10 |
| Top highlight | 1 dp `#FFFFFF` α 0.16 |
| Saturation boost | +10% (opsional) |
| Dukungan | Android 12+ (API 31) `RenderEffect`/`Modifier.blur`. **Fallback** API < 31 atau mode hemat daya: `surface.primary` solid α 0.92, tanpa blur |

Aturan: glass **hanya** di atas background bergradient atau konten scroll; maks. 2 elemen blur aktif per layar; tidak ada glass di atas glass.

### 9.4 Elevation & Shadow Tokens
| Token | Level | Shadow | Overlay surface |
|---|---|---|---|
| `elevation.none` | 0 | — | — |
| `elevation.card` | 1 | Tanpa drop shadow; border subtle + top highlight | — |
| `elevation.raised` | 2 | `0 4 16 0 #000000 α0.28` | — |
| `elevation.menu` | 3 | `0 8 24 0 #000000 α0.36` | `surface.modal` |
| `elevation.sheet` | 4 | `0 −8 32 0 #000000 α0.40` | `surface.modal` |
| `elevation.dialog` | 5 | `0 16 48 0 #000000 α0.48` | `surface.modal` |

Format shadow: `offsetX offsetY blur spread color`. Pada gelap, shadow lemah; pemisahan terutama dengan **border + highlight + surface**.

### 9.5 Border Highlight & Inner Highlight
- **Top-edge highlight**: gradient border vertikal `#FFFFFF α0.16 → α0.04` (atas → bawah) pada kartu, sheet, dialog.
- **Inner highlight**: inset 1 dp `#FFFFFF α0.04` pada kartu `strong`.

### 9.6 Scrim
| Token | Nilai |
|---|---|
| `scrim.dialog` | `#04070C` α 0.64 |
| `scrim.sheet` | `#04070C` α 0.56 |
| `scrim.blocking` (loading blocking) | `#04070C` α 0.72 |

---

## 10. Component Design Standards

> Semua komponen wajib mengikuti state: **Default, Pressed, Focused, Disabled, Loading** (jika berlaku), plus **Error** untuk input. State layer pressed = `interactive.pressed`; pada tombol putih = `#000000 α0.08`.

### 10.1 Primary Button
| Properti | Nilai |
|---|---|
| Tinggi | 52 dp, lebar penuh (atau min 120) |
| Fill | `color.surface.inverse` `#FFFFFF` |
| Teks | `button.large`, `text.on-inverse` `#0B111B` |
| Radius | 16 |
| Padding | 20 dp horizontal |
| Ikon | 20 dp, kiri teks, jarak 8 |
| Border | tidak ada |
| Shadow/Gradient | tidak ada |
| **Pressed** | overlay `#000000 α0.08`, scale 0.98 (100 ms) |
| **Focused** | ring 2 dp `interactive.focus` offset 2 |
| **Disabled** | fill `#FFFFFF α0.12`, teks `text.disabled`, tanpa ripple |
| **Loading** | label disembunyikan, spinner 20 dp `#0B111B`, lebar tetap, tidak dapat diklik |
| Aturan | Maks. 1 per layar/dialog; posisi sticky bawah atau di bawah form |

### 10.2 Secondary Button
| Properti | Nilai |
|---|---|
| Tinggi | 52 dp |
| Fill | `surface.card-strong` (`#FFFFFF α0.08`) |
| Border | 1 dp `border.default` |
| Teks | `button.large`, `text.primary` |
| Radius | 16 |
| **Pressed** | fill `#FFFFFF α0.14` |
| **Focused** | ring 2 dp `focus` |
| **Disabled** | fill `α0.04`, border `α0.06`, teks `disabled` |
| **Loading** | spinner 20 dp `text.primary` |
| Aturan | Berpasangan dengan primary (kiri = sekunder, kanan = primer), lebar sama 1:1 |

### 10.3 Tertiary Button (Text Button)
| Properti | Nilai |
|---|---|
| Tinggi | 44 dp (hit area 48) |
| Fill | transparan |
| Teks | `button.small`, `text.link` `#8DBBFF` (netral: `text.secondary`) |
| Padding | 12 dp horizontal |
| **Pressed** | latar `interactive.pressed`, radius 12 |
| **Disabled** | `text.disabled` |
| Aturan | Untuk aksi tidak kritis (Lewati, Batal, Lihat detail) |

### 10.4 Icon Button
| Varian | Ukuran | Detail |
|---|---|---|
| **Glass (default, mis. kembali)** | 44 dp, radius 12 | Fill `surface.glass`, border 1 dp `subtle`, ikon 24 dp `text.primary` |
| **Plain** | 48 dp hit area, ikon 24 dp | Tanpa fill, ikon `text.secondary` |
| **Filled-inverse** | 44 dp | Fill putih, ikon `#0B111B` (aksi utama kecil) |
| States | Pressed: `interactive.pressed`; Focus: ring 2 dp; Disabled: ikon `text.disabled` |
| Aksesibilitas | Wajib `contentDescription` |

### 10.5 Floating Action Button
| Properti | Nilai |
|---|---|
| Ukuran | 56 dp circle (Extended: tinggi 56, radius 28, padding 20, ikon 24 + label `button.large`) |
| Fill | `#FFFFFF`, ikon `#0B111B` |
| Shadow | `elevation.raised` |
| Posisi | 16 dp dari tepi kanan, 16 dp di atas nav bar |
| Perilaku | Mengecil (scale 0 → 1, 200 ms) saat scroll ke bawah; muncul saat scroll ke atas |
| Aturan | Hanya jika ada **satu aksi pembuatan utama** per layar; bukan untuk aksi destruktif |
| States | Pressed: overlay `#000 α0.08`, scale 0.96; Disabled: tidak dipakai (sembunyikan) |

### 10.6 Text Input
| Properti | Nilai |
|---|---|
| Tinggi | 56 dp (multiline: min 56, maks. 160 lalu scroll) |
| Fill | `surface.input` |
| Border | 1 dp `border.default` |
| Radius | 16 |
| Padding | 16 dp horizontal; label atas 12 sp |
| Teks | `input.text`, `text.primary`; placeholder `text.tertiary` |
| Label | `input.label`, `text.secondary`, di atas field (jarak 8 dp) |
| Helper/Error | `input.helper`, `text.tertiary` / `error.on-container` + ikon 16 dp |
| **Focused** | border 2 dp `interactive.focus`, fill `#FFFFFF α0.08`, focus glow ringan |
| **Error** | border 1.5 dp `error.main`, helper merah + ikon |
| **Disabled** | fill `α0.03`, teks `disabled` |
| **Loading** | indikator 16 dp di trailing (validasi async) |
| Perilaku | IME action sesuai konteks (Next/Done/Search); validasi saat blur/submit, bukan tiap ketukan; kolom trailing clear button 24 dp jika berisi |

### 10.7 Password Input
Sama dengan Text Input, ditambah:
- Trailing **toggle visibilitas** (ikon mata, 24 dp, hit area 48), `contentDescription` "Tampilkan/Sembunyikan kata sandi".
- Default tersembunyi; auto-hide saat app ke background.
- `FLAG_SECURE`/pencegahan screenshot pada layar sensitif **(rekomendasi, konfirmasi A4)**.
- Keyboard: `TYPE_TEXT_VARIATION_PASSWORD`, nonaktifkan autocorrect/suggestion; dukungan Autofill & password manager.
- Indikator kekuatan (opsional): bar 4 dp segmentasi 4 bagian memakai `error/warning/success` + label teks (bukan hanya warna).

### 10.8 Search Field
| Properti | Nilai |
|---|---|
| Tinggi | 48 dp, radius `pill` (999) |
| Fill | `surface.input`, border `subtle` |
| Ikon | Search 20 dp kiri `text.tertiary`; clear 20 dp kanan saat terisi |
| Teks | `input.text`, placeholder `text.tertiary` |
| Focused | border `focus` 1.5 dp; top bar berubah ke mode pencarian |
| Perilaku | Debounce 300 ms; tombol IME `Search`; hasil kosong → empty state |

### 10.9 Dropdown (Exposed Menu / Selector)
- Trigger: tampilan seperti Text Input, trailing ikon chevron-down 20 dp (rotasi 180° saat terbuka, 200 ms).
- Opsi: **Menu (§10.30)** untuk ≤ 7 opsi; **Bottom sheet** pilihan untuk > 7 atau layar kecil.
- Item opsi: tinggi 48 dp, teks `body.large`, terpilih: latar `interactive.selected` + ikon check 20 dp.
- States mengikuti Text Input.

### 10.10 Checkbox
| Properti | Nilai |
|---|---|
| Ukuran | 24 dp, hit area 48; radius 6 |
| Unchecked | Border 1.5 dp `border.strong`, fill transparan |
| Checked | Fill `#FFFFFF`, ikon check `#0B111B` 16 dp |
| Indeterminate | Fill `#FFFFFF`, garis minus |
| Label | `body.large`, jarak 12 dp |
| Disabled | Border/fill `α0.12`, label `disabled` |
| Focus | ring 2 dp `focus` |
| Animasi | Scale 0.8→1 + draw check 150 ms |

### 10.11 Radio Button
| Properti | Nilai |
|---|---|
| Ukuran | 24 dp, hit area 48 |
| Unselected | Ring 1.5 dp `border.strong` |
| Selected | Ring 1.5 dp `#FFFFFF`, dot 10 dp `#FFFFFF` |
| Label | `body.large` |
| Group | Satu pilihan; gunakan semantic `selectableGroup` |

### 10.12 Switch
| Properti | Nilai |
|---|---|
| Ukuran | Track 52×32, thumb 24 (on) / 16 (off) |
| Off | Track `#FFFFFF α0.12`, border `border.default`, thumb `#A9B4C2` |
| On | Track `interactive.focus` `#6FA8FF`, thumb `#FFFFFF` |
| Disabled | Track α0.06, thumb α0.3 |
| Animasi | Thumb translasi 200 ms emphasized |
| Aturan | Efek langsung (tanpa tombol Simpan); label di kiri, switch di kanan |

### 10.13 Card
| Varian | Spesifikasi |
|---|---|
| **card.default** | Fill `surface.card`, border 1 dp `subtle`, radius 20, padding 16, tanpa shadow, top-edge highlight |
| **card.strong** | Fill `surface.card-strong`, border `default`, padding 16–20 (selected/aktif) |
| **card.feature** | `gradient.card.feature` + sheen, radius 20, padding 16; **tab ikon** di kiri atas: container 40×40, radius 12, fill `#FFFFFF α0.08`, ikon 20 dp; judul kecil (`label.large`, `tertiary`) di atas, nilai (`numeric.medium`/`subheading`) di bawah — dipakai di grid 2 kolom (gap 12) |
| **card.hero** | Padding 20, boleh memuat 1 glass blur; maks. 1 per layar |
| **card.dashed** (drop/preview file) | Border 1.5 dp dashed `border.strong` (dash 6/6), fill `surface.card`, radius 20 |
| States | Pressed: fill `+0.04 α`, scale 0.99 (100 ms); Focus: ring 2 dp; Disabled: konten α 0.5; Loading: skeleton (§10.25) |
| Perilaku | Kartu klikabel seluruhnya (min 48 dp tinggi), hindari tombol bersarang dalam kartu klikabel kecuali jelas |

### 10.14 List Item
| Properti | Nilai |
|---|---|
| Tinggi | 56 (1 baris) / 72 (2 baris) / auto (3+) |
| Padding | 16 horizontal, 14 vertikal |
| Leading | Ikon container 40 dp (radius 12) atau avatar 40 dp, jarak ke teks 12 |
| Teks | Judul `subheading` `text.primary`; deskripsi `body.small` `text.secondary` (maks. 2 baris); meta `metadata` `tertiary` |
| Trailing | Chevron 20 dp / tombol teks kecil / switch / badge |
| Divider | 1 dp `divider`, inset kiri 68 dp (sejajar teks) |
| Pressed | Latar `interactive.pressed` penuh baris |
| Selected | `interactive.selected` + indikator kiri 3 dp `focus` (opsional) |
| Swipe | Aksi swipe (hapus/arsip) hanya jika ada alternatif lewat menu; wajib undo snackbar |
| Tabel web | Konversikan baris tabel ke **list item/card**: kolom utama = judul, kolom lain = meta/trailing; tidak ada scroll horizontal (konfirmasi A3) |

### 10.15 Navigation Bar (Bottom)
| Properti | Nilai |
|---|---|
| Tinggi | 72 dp + system inset |
| Latar | `gradient.glass.nav` + blur 24 dp; top border 1 dp `subtle` |
| Item | 3–5 (default 4), lebar rata, hit area penuh ≥ 48 |
| Ikon | 24 dp, jarak ke label 4 dp |
| Label | `label.small` 11 sp, selalu tampil |
| Aktif | Ikon **filled**, ikon+label `#FFFFFF`; indikator pill 56×28 `#FFFFFF α0.10` di belakang ikon |
| Tidak aktif | Ikon **outline**, `text.tertiary` |
| Badge | Dot 8 dp / numerik 20 dp di pojok kanan atas ikon |
| Perilaku | Reselect = scroll ke atas; state tiap tab dipertahankan; tidak menyembunyikan nav saat scroll (kecuali layar imersif) |

### 10.16 Top App Bar
| Properti | Nilai |
|---|---|
| Tinggi | 56 dp + status bar inset |
| Layout | Leading: icon button glass 44 (kembali) · Judul kecil `subheading` di samping (jarak 12) · Trailing: 1–2 icon button |
| Latar | Transparan di posisi atas (menyatu dengan gradient); saat scroll > 8 dp → `surface.glass` + blur + divider 1 dp (transisi 200 ms) |
| Judul hero | Judul besar (`heading.large`/`display`) berada **di bawah** bar di dalam konten, bukan di dalam bar |
| Perilaku | Collapse/ pin: bar tetap (pinned); judul hero tidak berpindah ke bar kecuali layar panjang |

### 10.17 Tab Navigation
| Properti | Nilai |
|---|---|
| Tinggi | 48 dp |
| Gaya | **Segmented/pill row**: teks `label.large`; aktif `text.primary` + latar pill `#FFFFFF α0.10` (radius 999, padding 16×8); tidak aktif `text.tertiary` |
| Jumlah | Scrollable jika > 4; item berjarak 8 dp |
| Counter | Badge numerik kecil (`label.medium`) setelah label |
| Perilaku | Swipe antar tab pada konten (ViewPager/HorizontalPager); indikator bergeser 250 ms |
| Aturan | Dipakai untuk filter/kategori satu layar; tidak untuk navigasi utama |

### 10.18 Bottom Sheet
Spesifikasi rinci di §11.4. Ringkas: radius atas 28, fill `surface.modal`, drag handle 36×4, padding 20, scrim 0.56.

### 10.19 Dialog
Spesifikasi rinci di §11.2. Ringkas: lebar 280–360 dp (maks. 88% layar), radius 28, padding 24.

### 10.20 Modal (Full-screen / Fokus)
Spesifikasi rinci di §11.3. Dipakai untuk alur multi-langkah/formulir panjang.

### 10.21 Tooltip
| Properti | Nilai |
|---|---|
| Fill | `#F5F7FA`, teks `#0B111B` `label.medium` |
| Radius | 8, padding 8×6, maks. lebar 220 |
| Muncul | Long-press 500 ms / fokus keyboard; hilang 2 s / saat lepas |
| Aturan | Hanya pelengkap ikon; informasi penting tidak boleh hanya di tooltip |

### 10.22 Badge
| Varian | Spesifikasi |
|---|---|
| Dot | 8 dp, `error.main`/`info.main`, border 2 dp `background.primary` |
| Numerik | Tinggi 20, min lebar 20, `label.medium`, fill `error.main`, teks `#FFFFFF`; > 99 → "99+" |
| Status teks kecil | `label.small`, container semantik (§10.23) |
| Aksesibilitas | Sertakan teks, mis. "3 notifikasi belum dibaca" |

### 10.23 Chip
| Varian | Spesifikasi |
|---|---|
| **Filter chip** | Tinggi 32, padding 12×0, radius 999, border 1 `default`, fill transparan; selected: fill `#FFFFFF α0.12`, border `strong`, ikon check 16 |
| **Status chip** | Tinggi 24, padding 8, radius 999, container semantik, `label.medium`; format: **ikon/dot 6 dp + teks** (contoh: ● Selesai) |
| **Input/assist chip** | 32 dp, trailing close 16 dp |
| States | Pressed: α +0.06; Disabled: α 0.5; Focus ring 2 dp |

### 10.24 Progress Indicator
| Jenis | Spesifikasi |
|---|---|
| Linear determinate | Tinggi 4 dp, track `#FFFFFF α0.12`, indikator `focus` (selesai → `success.main`), radius 999 |
| Linear indeterminate | Segmen 40% bergerak 1400 ms linear loop |
| Circular | 24 dp (inline) / 40 dp (layar), stroke 3 dp, `text.primary`/`focus` |
| Step progress | Titik/segmen 4 dp; aktif `#FFFFFF`, lampau `accent.secondary`, belum `α0.12` |
| Label | Persentase `label.medium` `tertiary` bila perlu |
| Aturan | Operasi > 1 s tampilkan progress; > 10 s tampilkan persentase/estimasi |

### 10.25 Loading State
- **Skeleton** untuk list/kartu: blok `#FFFFFF α0.06`, shimmer gradien `α0.06→0.12→0.06`, sudut 45°, durasi 1400 ms linear loop; radius sesuai komponen asli.
- **Spinner** hanya untuk aksi singkat (< 2 s) / di dalam tombol.
- **Pull-to-refresh**: indikator 40 dp, `focus`.
- **Blocking loading** (jarang): scrim `blocking` + card kecil spinner 40 dp + teks; wajib bisa dibatalkan bila memungkinkan.
- `reduced motion`: ganti shimmer dengan opasitas statis.

### 10.26 Empty State
| Properti | Nilai |
|---|---|
| Layout | Tengah vertikal & horizontal, maks. lebar 280 dp |
| Ikon/ilustrasi | 96 dp, stroke, `accent.secondary` pada container lingkaran `α0.06` 120 dp |
| Judul | `heading.small` `text.primary` |
| Deskripsi | `body.medium` `text.secondary`, maks. 3 baris |
| Aksi | 1 tombol primer/sekunder, jarak 24 dp |
| Aturan | Tulis apa yang terjadi + langkah selanjutnya; bukan pesan generik |

### 10.27 Error State
| Properti | Nilai |
|---|---|
| Level layar | Ikon `error` 48 dp `error.main`, judul `heading.small`, deskripsi jelas (bukan kode teknis), tombol "Coba lagi" (primer) + "Hubungi bantuan" (tersier) |
| Level inline | Container `error.container` + border + ikon 20 + teks `body.small` |
| Offline | Banner persisten (§12) + konten cache jika tersedia |
| Aturan | Jelaskan **apa**, **kenapa**, **apa yang bisa dilakukan** |

### 10.28 Success State
| Properti | Nilai |
|---|---|
| Ikon | Check lingkaran 64 dp, `success.main` pada container `success.container` |
| Judul | `heading.small`; deskripsi `body.medium` |
| Aksi | Primary "Selesai"; opsional sekunder "Lihat detail" |
| Animasi | Scale 0.6→1 + draw check, 300 ms emphasized; haptic `CONFIRM` |
| Aturan | Sukses kecil → snackbar; sukses alur penting → layar/dialog sukses |

### 10.29 File Attachment Component
| Properti | Nilai |
|---|---|
| **Preview card (referensi dokumen)** | `card.dashed`, tinggi min 200 dp; ikon dokumen 56 dp putih di tengah, nama file `subheading` (maks. 2 baris, ellipsis tengah untuk ekstensi), meta `metadata` (tipe · ukuran · halaman) |
| **Row lampiran** | Tinggi 64, ikon tipe 40 dp (container radius 12), nama `subheading` (1 baris ellipsis tengah), meta `metadata`, trailing: menu/aksi 48 dp |
| **Dropzone/Picker** | Tombol sekunder "Tambah file" + `card.dashed`; memakai Storage Access Framework / Photo Picker |
| **Upload progress** | Linear 4 dp di bawah row, teks persentase; batal = icon button |
| **Error** | Container error di row + tombol "Ulangi" |
| **Aksi utama** | Tombol primer penuh lebar ("Unduh") dengan ikon download 20 |
| Aturan | Tampilkan ukuran & tipe; batasi dimensi preview; jangan menampilkan path teknis; validasi tipe/ukuran dengan pesan inline |

### 10.30 Context Menu
| Properti | Nilai |
|---|---|
| Fill | `surface.modal` + blur opsional, border `default`, radius 16, `elevation.menu` |
| Lebar | 200–280 dp, padding vertikal 8 |
| Item | Tinggi 48, padding 16, ikon 20 + teks `body.large`, jarak 12 |
| Destruktif | Item terakhir, dipisah divider, teks & ikon `error.main` |
| Muncul | Dari titik jangkar, scale 0.9→1 + fade 150 ms, `transform-origin` di jangkar |
| Perilaku | Dismiss: ketuk luar/back; long-press pada item list membuka menu + haptic `LONG_PRESS`; maks. 7 item |

### 10.31 PIN Keypad & Indicator Dots (Vault Security — v1.1.0)
| Properti | Nilai |
|---|---|
| **PIN Indicator Dots** | 6 lingkaran diameter `12 dp`, jarak `16 dp` (`spacing.4`); kosong = border `1.5 dp` `border.strong`; terisi = fill `#FFFFFF` (scale `100 ms`); error = `error.main` + animasi guncang `±8 dp` (`250 ms`) |
| **Tactile Keypad** | Grid 3×4, lebar sel maks. `80 dp`, tinggi `60 dp`, radius `radius.lg` (`20 dp`), gap `12 dp`; fill `surface.card`, border `subtle`; angka `typography.numeric.large` (`32 sp`, `tnum`, `text.primary`) |
| **Slot Bawah Keypad** | Kiri bawah = tombol Biometrik (ikon `24 dp`, disembunyikan bila tidak aktif); tengah = `0`; kanan bawah = Backspace (ikon `24 dp`) |
| **Cooldown Banner** | Jika terkunci sementara: keypad disabled (`opacity.disabled.content`), tampilkan inline banner `warning.container` dengan timer `MM:SS` (`tnum`) dan tombol tersier *"Pulihkan dengan 12 Kata"* |

### 10.32 12-Word Recovery Phrase Grid & Verification Slots (v1.1.0)
| Properti | Nilai |
|---|---|
| **Grid Kata** | 2 kolom × 6 baris, gap `12 dp`; tiap sel tinggi min `48 dp`, radius `radius.sm` (`12 dp`), fill `surface.input`, border `default` |
| **Tipografi Sel** | Nomor urut `01`–`12` (`typography.metadata`, `text.tertiary`, `tnum`) + kata (`font.family.mono` 15 sp, `text.primary`) |
| **Tabir Privasi** | Default tertutup (*blur/masked*) dengan tombol sekunder *"Ketuk untuk Menampilkan 12 Kata"*; wajib `FLAG_SECURE`; **dilarang** tombol salin ke clipboard |
| **Slot Verifikasi** | 4 sel acak berlabel nomor urut (mis. *"Kata ke-03"*) dengan input/pilihan kata; error inline jika kata tidak cocok |

### 10.33 Secret Field Card (Masked Credential Viewer — v1.1.0)
| Properti | Nilai |
|---|---|
| **Container** | Fill `surface.card`, border `subtle`, radius `radius.md` (`16 dp`), padding `16 dp` |
| **Konten** | Label atas `input.label` `text.tertiary`; nilai `font.family.mono` (`text.primary`); default tertutup (`•••• •••• 4821` untuk Tier-2, `••••••••••••` untuk Tier-1 `CRITICAL`) |
| **Trailing Actions** | Maks. 2 *Plain Icon Button* (hit area `48 dp`): toggle visibilitas (ikon mata) dan salin (ikon copy); untuk Tier-1 menampilkan chip kecil *"Perlu Verifikasi"* sebelum dibuka |
| **Auto-Hide** | Nilai terbuka otomatis kembali tertutup setelah 30 detik atau saat layar berpindah ke background |

### 10.34 Family Profile Card & Switcher Pill (v1.1.0)
| Properti | Nilai |
|---|---|
| **Home Profile Card** | Menggunakan `card.feature` (§10.13) dalam grid 2 kolom; sudut kiri atas avatar/ikon `40 dp` (`radius.sm`); nama profil `subheading`, ringkasan jumlah item `metadata` |
| **State Profil Aktif** | Fill `surface.card-strong`, border `1.5 dp` `interactive.focus`, chip status `● Aktif` (`info.container`) |
| **Context Switcher Pill** | Pada Top App Bar Kredensial/Catatan: pill tinggi `36 dp` (hit area `48 dp`), `radius.pill`, fill `surface.glass`, avatar `20 dp` + nama profil + chevron-down `16 dp` → membuka *Bottom Sheet* pemilih profil |

### 10.35 Vault Lock Screen & Recent Apps Privacy Veil (v1.1.0)
| Properti | Nilai |
|---|---|
| **Lock Screen** | Latar `gradient.background.hero` (`hero.strong`), ikon gembok dalam container kaca `56 dp` (`radius.md`), judul `heading.medium`, *PIN Indicator Dots* + *Keypad*, dan pemicu `BiometricPrompt` |
| **Recent Apps Veil** | Saat `ON_PAUSE` / kehilangan fokus, overlay penuh `#070B12` dengan simbol monokrom PAPIC di tengah untuk mencegah kebocoran cuplikan layar |

---

## 11. Modal & Dialog System

### 11.1 Pemilihan Pola
| Kebutuhan | Pola | Alasan |
|---|---|---|
| Konfirmasi singkat (Ya/Tidak), informasi kritis, aksi destruktif | **Dialog** | Menghentikan alur, keputusan cepat |
| Pilihan/aksi kontekstual, filter, form pendek (≤ 3 field), detail ringan | **Bottom sheet** | Dekat jempol, dapat di-dismiss |
| Alur multi-langkah, form panjang, preview besar | **Modal fullscreen** | Fokus penuh, area luas |
| Umpan balik non-blokir | Snackbar/toast (§12) | Tidak mengganggu |

### 11.2 Dialog
| Parameter | Nilai |
|---|---|
| Posisi | Tengah layar |
| Lebar | min 280, maks. 360 dp; ≤ 88% lebar layar; margin 24 dp |
| Tinggi | Wrap content, maks. 80% tinggi layar (konten scroll) |
| Fill | `surface.modal`, border `subtle`, top highlight |
| Radius | 28 |
| Padding | 24 dp; jarak judul–isi 12; isi–aksi 24 |
| Judul | `heading.small`, maks. 2 baris |
| Isi | `body.medium` `text.secondary` |
| Aksi | Baris 2 tombol 52 dp (kiri sekunder, kanan primer), gap 12; bila teks panjang → vertikal (primer di atas) |
| Overlay | `scrim.dialog` α 0.64 |
| Elevation | `elevation.dialog` |
| Ikon (opsional) | 48 dp container lingkaran di atas judul, rata tengah |

**Varian:**
| Varian | Karakter | Aksi |
|---|---|---|
| Konfirmasi | Pertanyaan jelas | Batal (sekunder) · Konfirmasi (primer) |
| Informasional | Satu pesan | Satu tombol primer "Mengerti" |
| Destruktif | Ikon peringatan `error`; judul menyebut objek yang terdampak ("Hapus 3 file?"); deskripsi menjelaskan konsekuensi | Batal (sekunder, **default fokus**) · tombol hapus: fill `error.main`, teks `#FFFFFF`; hindari kata "OK"/"Ya" — gunakan kata kerja spesifik |
| Izin (permission rationale) | Ikon konteks; jelaskan manfaat | "Nanti" · "Izinkan" |

Aturan dialog:
- Semua teks tombol berupa **kata kerja spesifik**.
- Aksi destruktif **tidak** pernah berada di posisi primer putih; memakai fill error.
- Aksi tidak dapat diurungkan: minta konfirmasi; aksi dapat diurungkan: lakukan langsung + snackbar Undo.

### 11.3 Modal Fullscreen
- Menutupi layar penuh, background mengikuti gradient `hero.subtle`/`hero.none`.
- Top app bar: tombol **Tutup (X)** di kiri, judul, aksi Simpan di kanan (tersier) atau tombol primer sticky bawah.
- Transisi: slide-up + fade (§14); keluar: slide-down.
- Dismiss: back/gesture → jika ada perubahan belum disimpan, tampilkan dialog "Buang perubahan?".

### 11.4 Bottom Sheet
| Parameter | Nilai |
|---|---|
| Fill | `surface.modal`, border atas `highlight`, radius atas 28 |
| Drag handle | 36×4 dp, `#FFFFFF α0.24`, 12 dp dari atas |
| Padding | 20 horizontal; 16 atas (setelah handle); bawah 24 + nav inset |
| Tinggi | Wrap content; maks. 90% tinggi; **modal** = scrim `scrim.sheet` 0.56 |
| Varian | *Modal* (default, blokir) · *Standard* (non-blokir, persisten; jarang) |
| Snap | Collapsed (peek 25%) / Half (50%) / Full (90%) bila konten besar |
| Isi | Judul `heading.small` + daftar aksi (list item 56 dp) atau form pendek |
| Aksi | Tombol primer sticky bawah di dalam sheet |
| Dismiss | Swipe turun (ambang 30% tinggi atau kecepatan > 1000 dp/s), tap scrim, back; saat form kotor → konfirmasi |
| Keyboard | Sheet naik di atas IME (`imePadding`), sheet tidak menutupi field fokus |
| Aksesibilitas | `paneTitle`, fokus awal ke judul, aksi "Tutup" untuk TalkBack |

### 11.5 Animasi & Perilaku Umum
| Pola | Masuk | Keluar |
|---|---|---|
| Dialog | Fade 0→1 + scale 0.92→1, **250 ms** `easing.emphasized-decelerate` | Fade 1→0 + scale 1→0.96, **150 ms** `easing.accelerate` |
| Bottom sheet | Translasi Y dari bawah, **300 ms** `emphasized-decelerate` | **200 ms** `accelerate` |
| Fullscreen modal | Slide-up 100% + fade, **350 ms** | Slide-down **250 ms** |
| Scrim | Fade 0→target **200 ms** | **150 ms** |

| Perilaku | Aturan |
|---|---|
| Back button / gesture (predictive back) | Menutup lapisan teratas; pada form kotor → konfirmasi; dialog **informasional** ditutup oleh back |
| Outside tap | Dialog informasi/konfirmasi biasa: dismiss; Dialog **destruktif & proses berlangsung & izin kritis**: **tidak** dismiss; Sheet: dismiss |
| Fokus | Fokus awal ke judul (TalkBack) / field pertama; fokus dikembalikan ke pemicu setelah ditutup |
| Stacking | Maks. 1 dialog + 1 snackbar; tidak ada dialog di atas dialog |
| Rotasi/konfigurasi | State dipertahankan |
| Aksesibilitas | `role=dialog`, `isTraversalGroup`, scrim tidak dapat difokus, `LiveRegion` untuk perubahan |

---

## 12. Notification & Feedback System

### 12.1 Matriks
| Jenis | Kapan | Posisi | Durasi | Dismiss |
|---|---|---|---|---|
| **Toast** | Konfirmasi netral singkat tanpa aksi (disalin) | Bawah tengah, 24 dp di atas nav | 2000 ms | Otomatis |
| **Snackbar** | Hasil aksi + opsi (Undo) | Bawah, di atas nav bar/FAB, margin 16 | 4000 ms (dengan aksi 6000 ms) | Otomatis/swipe/aksi |
| **Inline notification** | Validasi, status kontekstual dalam konten | Di dalam layout (dekat sumber) | Persisten sampai selesai | Kondisional |
| **Banner** | Status sistem penting (offline, sesi habis, sinkron gagal) | Di bawah top bar, full-width margin 20 | Persisten | Tombol tutup/aksi/kondisi pulih |
| **Success feedback** | Aksi berhasil | Snackbar / layar sukses | 4 s | — |
| **Error feedback** | Kegagalan | Inline (form) / Snackbar (aksi) / Layar (kritis) | Persisten (inline) / 6 s | Manual |
| **Warning feedback** | Risiko | Inline/Banner | Persisten | Manual |
| **Loading feedback** | Operasi berjalan | Skeleton/spinner (§10.25) | Selama proses | — |
| **Progress feedback** | Upload/unduh | Linear/Row, notifikasi sistem untuk background | Sampai selesai | Batal |
| **Permission notification** | Rationale izin | Dialog/Bottom sheet kontekstual | — | Pilihan pengguna |

### 12.2 Spesifikasi Visual
| Jenis | Spesifikasi |
|---|---|
| **Snackbar** | Tinggi min 48, radius 16, margin 16 horizontal; fill `#F5F7FA` (inverse) atau `surface.modal` + border; teks `body.medium` (inverse: `#0B111B`), maks. 2 baris; tombol aksi tersier `label.large` di kanan (min 48 dp); ikon 20 dp opsional di kiri; shadow `elevation.menu` |
| **Toast** | Pill, fill `surface.modal` α 0.96, border `subtle`, teks `body.medium`, padding 16×10; tidak ada aksi |
| **Inline** | Container semantik (§4.6), border 1 dp, radius 16, padding 12–16, ikon 20 + teks `body.small` |
| **Banner** | Container semantik, radius 16, margin 20 dp, padding 16, ikon 24, judul `subheading`, deskripsi `body.small`, aksi tersier; satu baris tinggi min 56 |
| **Varian semantik** | Success: ikon check-circle; Warning: triangle-alert; Error: alert-circle; Info: info — **ikon wajib** |

### 12.3 Animasi
- Masuk: slide-up 16 dp + fade, **250 ms** `emphasized-decelerate`; keluar: fade + slide-down 8 dp, **150 ms**.
- Banner: expand tinggi 250 ms.
- `reduced motion`: hanya fade 100 ms.

### 12.4 Aturan
1. Snackbar **tidak boleh menutupi** tombol primer/aksi penting; naikkan layout (`Scaffold snackbarHost`) atau tempatkan di atas nav/FAB.
2. Maks. 1 snackbar tampil; yang baru menggantikan yang lama (antrian maks. 2).
3. Pesan: singkat, spesifik, aktif ("Berkas dihapus", bukan "Operasi berhasil").
4. Aksi destruktif yang dapat diurungkan → snackbar dengan **Undo** (6 s).
5. Error kritis (data hilang, auth) **tidak** boleh hanya toast.
6. Tidak lebih dari 1 banner persisten bersamaan; prioritas: sesi/keamanan > offline > info.
7. Haptic: sukses `CONFIRM`, error `REJECT` (opsional, hormati pengaturan sistem).
8. Notifikasi sistem Android: channel dibedakan (Keamanan, Aktivitas, Unduhan); ikon status monokrom; warna aksen `#6FA8FF`.
9. Permission: jangan meminta izin saat app diluncurkan; minta saat fitur dibutuhkan, tampilkan rationale terlebih dahulu; bila ditolak permanen → arahkan ke Pengaturan dengan dialog.

---

## 13. Iconography

### 13.1 Gaya & Library
| Aspek | Standar |
|---|---|
| Gaya dasar | **Outline linear**, sudut membulat, tanpa isi (dasar) |
| Library rekomendasi | **Material Symbols Rounded** (weight 400, grade 0, optical size 24, fill 0 / 1) — alternatif setara: Lucide (stroke 1.75). **Pilih satu dan jangan campur** |
| Pengecualian | Ikon **aktif** pada navigasi bawah menggunakan **varian filled** dari keluarga yang sama (aturan resmi §13.5) |
| Ikon ilustratif/empty | Stroke 1.5 dp |
| Dilarang | Ikon 3D, emoji sebagai ikon UI, ikon berwarna multi, campuran library |

### 13.2 Ukuran
| Token | dp | Penggunaan |
|---|---|---|
| `icon.size.xs` | 16 | Inline teks kecil, helper, chip |
| `icon.size.sm` | 20 | Dalam tombol, list trailing, field |
| `icon.size.md` | 24 | **Default** (nav, top bar, icon button) |
| `icon.size.lg` | 32 | Ikon penegasan |
| `icon.size.xl` | 48 | Empty/error ringkas |
| `icon.size.2xl` | 56 | Preview dokumen |
| `icon.size.hero` | 96 | Ilustrasi empty state |

### 13.3 Stroke & Alignment
- Stroke visual setara **1.75 dp** pada 24 dp (Material Symbols: weight 400); skala proporsional.
- Live area 20×20 dalam kanvas 24×24 (padding 2).
- Optical alignment: ikon sejajar tengah dengan tinggi baris teks; kompensasi 0.5 dp bila perlu.
- Gunakan `contentDescription = null` untuk ikon dekoratif; deskripsi bermakna untuk ikon tunggal aksi.

### 13.4 Warna
| Konteks | Warna |
|---|---|
| Default | `text.secondary` |
| Aktif/penting | `text.primary` / `#FFFFFF` |
| Tidak aktif | `text.tertiary` |
| Disabled | `text.disabled` |
| Semantik | Warna status (`*.main`) |
| Di atas tombol putih | `#0B111B` |

### 13.5 Aturan Penggunaan
- **Tombol**: ikon 20 dp di kiri teks (jarak 8); ikon-saja memakai Icon Button + deskripsi; ikon trailing hanya chevron/arrow.
- **Navigasi bawah**: tidak aktif = outline `tertiary`; aktif = **filled** putih (satu-satunya pengecualian outline/filled yang sah).
- **Top bar**: 24 dp, outline, `text.primary`.
- **List item**: ikon leading dalam container 40 dp (ikon 20 dp, `text.secondary`).
- Satu makna = satu ikon di seluruh aplikasi; daftarkan padanan ikon di tabel internal.
- Ikon harus dapat dikenali tanpa label untuk aksi umum (kembali, cari, tutup, lebih, bagikan, unduh); aksi khusus memerlukan label.

---

## 14. Motion & Animation

### 14.1 Prinsip
Cepat, halus, bertujuan. Gerakan menjelaskan hubungan spasial atau memberi umpan balik; tidak ada animasi dekoratif yang berulang tanpa fungsi.

### 14.2 Durasi & Easing
| Token | Nilai |
|---|---|
| `animation.duration.instant` | 50 ms |
| `animation.duration.fast` | 100 ms |
| `animation.duration.short` | 150 ms |
| `animation.duration.medium` | 250 ms |
| `animation.duration.long` | 350 ms |
| `animation.duration.xlong` | 500 ms |
| `animation.easing.standard` | `cubic-bezier(0.2, 0, 0, 1)` |
| `animation.easing.emphasized-decelerate` | `cubic-bezier(0.05, 0.7, 0.1, 1)` |
| `animation.easing.accelerate` | `cubic-bezier(0.3, 0, 0.8, 0.15)` |
| `animation.easing.linear` | `linear` (shimmer, progress indeterminate) |

### 14.3 Standar per Interaksi
| Interaksi | Durasi | Easing | Gerakan |
|---|---|---|---|
| Button feedback | 100 ms | standard | Scale 1→0.98 + state layer |
| Card press | 100 ms | standard | Scale 1→0.99 + fill +α0.04 |
| Ripple | Default platform | — | Warna `interactive.pressed`, bounded |
| Page transition (maju) | 300 ms | emphasized-decelerate | Shared-axis X: masuk dari kanan 30 dp + fade; keluar ke kiri −30 dp + fade |
| Page transition (mundur) | 250 ms | standard | Kebalikan arah; mendukung **predictive back** (animasi mengikuti gestur) |
| Navigasi tab bawah | 200 ms | standard | **Fade-through** (fade 90 ms out → 110 ms in) + scale 0.98→1 |
| Modal fullscreen | 350 / 250 ms | emphasized / accelerate | Slide-up / slide-down |
| Dialog | 250 / 150 ms | §11.5 | Fade + scale |
| Bottom sheet | 300 / 200 ms | §11.5 | Slide-up |
| Snackbar | 250 / 150 ms | emphasized | Slide-up + fade |
| Top bar scroll | 200 ms | standard | Transisi transparan → glass |
| Switch/checkbox | 150–200 ms | standard | Thumb/tanda |
| Loading skeleton | 1400 ms loop | linear | Shimmer |
| Spinner | 1000 ms loop | linear | Rotasi |
| Progress determinate | 300 ms | standard | Animasi lebar |
| Success | 300 ms | emphasized | Scale 0.6→1 + draw check |
| List item masuk | 200 ms, stagger 30 ms (maks. 6 item) | emphasized | Fade + translasi Y 8 dp (hanya pada pemuatan pertama) |
| Hero glow | Statis | — | **Tidak dianimasikan** (hemat daya) |

### 14.4 Aturan
1. Maks. durasi interaksi 350 ms (kecuali loop).
2. Hanya animasikan `transform` dan `opacity` bila memungkinkan; hindari animasi `blur`.
3. Satu fokus gerakan per layar; tidak ada animasi paralel yang bersaing.
4. **Reduced motion** (Settings > Remove animations / `ANIMATOR_DURATION_SCALE = 0`): transisi menjadi fade 100 ms; hilangkan shimmer, stagger, scale.
5. Haptic hanya untuk konfirmasi bermakna.
6. 60 fps minimal (frame ≤ 16.6 ms); uji pada perangkat low-end.

---

## 15. Navigation & Android Interaction

### 15.1 Struktur Navigasi
| Pola | Aturan |
|---|---|
| **Bottom navigation** | 3–5 destinasi utama (rekomendasi 4); tiap destinasi memiliki back stack sendiri |
| **Top app bar** | Judul layar & aksi kontekstual; tombol kembali pada layar level 2+ |
| **Navigation drawer** | **Tidak** digunakan secara default (konflik gestur back & dua pola). Gunakan hanya bila destinasi > 5 dan dikonfirmasi; pada tablet gunakan navigation rail |
| **Tab** | Hanya untuk sub-kategori dalam layar |
| Deep link | Setiap layar utama dapat dibuka via deep link; menjaga back stack sintetis |

> Jangan membawa pola web (hamburger menu, breadcrumb, hover menu, tabel lebar, link-berwarna biru di mana-mana, paginasi nomor). Ganti dengan: bottom nav, list/card, infinite scroll/paging, sheet.

### 15.2 System Bars & Edge-to-Edge
Lihat §7.5. Tambahan: pada layar imersif (viewer dokumen penuh), sembunyikan bar via `WindowInsetsControllerCompat` dengan *transient show on swipe*.

### 15.3 Back Behavior
| Situasi | Perilaku |
|---|---|
| Layar level dalam | Kembali ke layar sebelumnya (predictive back animasi) |
| Tab non-utama | Kembali ke tab utama (Home), lalu keluar |
| Layar utama (root) | Konfirmasi keluar **tidak** diperlukan; app ke background |
| Dialog/sheet | Menutup |
| Form kotor | Dialog "Buang perubahan?" |
| Proses berlangsung | Dialog "Batalkan proses?" |
| Gestur back | Aktifkan `enableOnBackInvokedCallback`; dukung predictive back |

### 15.4 Keyboard (IME)
- `windowSoftInputMode = adjustResize` + `imePadding`.
- Field fokus tidak boleh tertutup; scroll otomatis ke field aktif.
- Tombol IME sesuai konteks (Next → Done/Search/Send).
- Tutup keyboard saat ketuk di luar field / scroll ke bawah yang signifikan.
- Tombol sticky bawah naik bersama IME.

### 15.5 Scroll
- Overscroll: stretch (Android 12+), bukan glow.
- Top bar → glass saat scroll; nav bawah tetap.
- Scroll position dipertahankan pada tab/back.
- List panjang gunakan lazy list (`LazyColumn`/`RecyclerView`) + paging.
- Pull-to-refresh pada list sumber data jarak jauh.

### 15.6 Transisi Layar
Lihat §14.3. Shared-axis X untuk hirarki, fade-through untuk setara, container transform opsional untuk kartu → detail (durasi 350 ms).

### 15.7 Permission Handling
1. Minta izin **kontekstual** (just-in-time), tidak saat start.
2. Tampilkan rationale (dialog/sheet) sebelum prompt sistem bila izin bersifat sensitif.
3. Jika ditolak: fitur terdegradasi dengan elegan + pesan inline + tombol "Buka Pengaturan".
4. Izin yang relevan (rekomendasi, konfirmasi A5): notifikasi (Android 13+ `POST_NOTIFICATIONS`), kamera (pemindai), penyimpanan via Photo Picker/SAF (hindari izin luas), biometrik.
5. Biometrik: gunakan `BiometricPrompt` sistem dengan fallback kredensial perangkat/PIN.

### 15.8 Keamanan UI (Rekomendasi untuk aplikasi "vault", konfirmasi A4/A6)
- Pertimbangkan `FLAG_SECURE` pada layar sensitif.
- Sembunyikan konten pada tampilan "Recent apps" (blur/solid `#070B12`).
- Auto-lock setelah N menit tak aktif → layar kunci bertema gelap yang sama.
- Salinan nilai sensitif ke clipboard ditandai sensitif + auto-clear.

---

## 16. Responsive & Adaptive Layout

### 16.1 Window Size Classes (acuan lebar dp)
| Kelas | Lebar | Perangkat | Layout |
|---|---|---|---|
| Compact-S | < 360 | Ponsel kecil | Padding 16 dp, grid 1 kolom bila kartu memuat teks panjang |
| **Compact** | 360–599 | **Ponsel standar/besar (basis desain)** | Padding 20, grid kartu 2 kolom |
| Medium | 600–839 | Ponsel lipat terbuka, tablet kecil | Padding 32; **navigation rail** 80 dp (ganti bottom nav); 2 pane opsional |
| Expanded | ≥ 840 | Tablet, landscape besar | Padding 40; rail/drawer permanen; list-detail 2 pane; konten maks. lebar 840 dp (tengah) |

Basis desain: **412 × 915 dp** (ponsel standar); uji pada 320, 360, 393, 412, 480 dp.

### 16.2 Aturan Adaptasi
| Aspek | Compact-S | Compact | Medium | Expanded |
|---|---|---|---|---|
| Screen padding | 16 | 20 | 32 | 40 |
| Grid kartu | 1–2 kol | 2 kol | 3 kol | 3–4 kol |
| Navigasi | Bottom nav (label tetap) | Bottom nav | Rail | Rail/drawer |
| Dialog lebar maks. | 280 | 360 | 400 | 480 |
| Bottom sheet | Penuh lebar | Penuh lebar | Maks. 560 dp tengah | Maks. 640 dp tengah |
| Tipografi | Tidak mengecil di bawah skala | Skala standar | Skala standar | Opsional display +2 sp |

### 16.3 Aturan
- Gunakan `Modifier.widthIn` / `ConstraintLayout` / `sw` qualifier, bukan ukuran tetap.
- Tinggi komponen **tidak** diskalakan oleh lebar layar; hanya spacing/grid.
- Landscape ponsel: nav bawah tetap; konten maks. lebar 600 dp tengah; hero glow tinggi dibatasi 280 dp.
- Foldable: hindari konten menyeberang engsel (`FoldingFeature`); mode tabletop untuk viewer/pemindai.
- Layar pendek (< 640 dp tinggi): kurangi spacing hero 40 → 24.
- Display scale/font scale besar: lihat §17.

---

## 17. Accessibility

### 17.1 Kontras
| Elemen | Minimum |
|---|---|
| Teks isi (< 18 sp / < 14 sp bold) | **4.5 : 1** |
| Teks besar (≥ 18 sp / ≥ 14 sp bold) | 3 : 1 |
| Komponen UI & ikon informatif, border input | **3 : 1** terhadap latar sekitar |
| State fokus | 3 : 1 |

Border input `α0.12` memiliki kontras rendah → **fill input + label + ikon** harus menjadi penanda utama; border fokus/eror wajib 3:1+. Untuk elemen bergantung border sebagai satu-satunya penanda batas, gunakan `border.strong` (`α0.20`) bersama fill. Verifikasi kontras pada titik gradient paling terang.

### 17.2 Ukuran & Skala Teks
- Semua teks dalam **sp**; dukung font scale hingga **200%** (Compact) tanpa kehilangan fungsi.
- Pada skala > 130%: kartu grid 2 kolom → 1 kolom; tombol berdampingan → vertikal; tinggi tombol/input `wrapContent` dengan min tetap (bukan tinggi mutlak); label nav tetap tampil (ellipsis, maks. 1 baris) atau diganti tooltip.
- Jangan mengunci tinggi komponen yang memuat teks.

### 17.3 Touch Target
- Minimum **48×48 dp**, jarak antar target ≥ 8 dp.
- Target visual kecil diperluas dengan area sentuh (`minimumInteractiveComponentSize`).

### 17.4 Screen Reader (TalkBack)
| Aspek | Aturan |
|---|---|
| contentDescription | Semua ikon aksi & gambar informatif; dekoratif = `null` |
| Role | Tombol, checkbox, switch, tab, radio memiliki role/semantics benar |
| State | `selected`, `checked`, `expanded`, `disabled`, `error` diumumkan |
| Judul | Tandai `heading()` untuk judul section/layar |
| Urutan fokus | Logis atas→bawah, kiri→kanan; hero → konten → aksi |
| Pengelompokan | Kartu = satu grup (`mergeDescendants`) dengan label ringkas, kecuali kartu berisi beberapa aksi |
| Live region | Snackbar/banner `polite`; error kritis `assertive` |
| Dialog | Fokus masuk ke judul; kembali ke pemicu setelah tutup |
| Aksi kustom | Swipe/long-press dibuat tersedia sebagai `customActions` |

### 17.5 Keyboard / D-pad / Switch Access
- Urutan Tab logis; fokus terlihat (ring 2 dp `focus`, offset 2).
- Semua aksi dapat dijalankan tanpa gestur kompleks.
- Mendukung keyboard eksternal (Enter/Space mengaktifkan, Esc = back).

### 17.6 Reduced Motion & Efek
- Hormati `Remove animations` & `reduce motion`.
- Mode **Hemat Daya/Transparency reduced**: ganti blur glass dengan solid (§9.3).
- Tidak ada kilatan > 3 Hz.

### 17.7 Indikator Status Tidak Bergantung Warna
- Status selalu menyertakan **ikon + teks** (Sukses ✓, Peringatan ▲, Error ⓘ/!, Info i).
- Chip status: dot bukan satu-satunya pembeda; selalu ada label.
- Grafik/progress: tambahkan label/persentase/pola.
- Error input: ikon + teks helper, tidak hanya border merah.

### 17.8 Dialog & Notifikasi
- Dialog: `role`, judul, fokus terjebak, back menutup (kecuali aturan §11.5).
- Snackbar: durasi cukup (≥ 4 s; 6 s dengan aksi), dapat di-dismiss; opsi waktu tunggu mengikuti `AccessibilityManager.getRecommendedTimeoutMillis`.
- Pesan error: jelas, dapat dipahami, tunjukkan cara memperbaiki.

### 17.9 Kemudahan Penggunaan
- Bahasa sederhana, kata kerja jelas, konsisten.
- Cegah kesalahan: konfirmasi aksi destruktif, Undo.
- Jangan membatasi orientasi tanpa alasan.
- Visual tidak boleh dikorbankan menjadi kurang jelas: bila efek memengaruhi keterbacaan, **efek yang dihapus**, bukan keterbacaan.

---

## 18. Design Tokens

> Penamaan: `kategori.sub.varian`. Platform mapping: Compose → `object`/`CompositionLocal`; XML → `colors.xml`, `dimens.xml`, `styles/themes`. Nilai α ditulis sebagai persen alpha; ARGB hex disertakan untuk kemudahan.

### 18.1 Color Tokens
| Token | Nilai | ARGB |
|---|---|---|
| `color.background.primary` | `#070B12` | `#FF070B12` |
| `color.background.secondary` | `#0B111B` | `#FF0B111B` |
| `color.background.elevated` | `#101826` | `#FF101826` |
| `color.surface.primary` | `#111A27` | `#FF111A27` |
| `color.surface.secondary` | `#162030` | `#FF162030` |
| `color.surface.card` | `#FFFFFF` @5% | `#0DFFFFFF` |
| `color.surface.card-strong` | `#FFFFFF` @8% | `#14FFFFFF` |
| `color.surface.modal` | `#0F1724` @96% | `#F50F1724` |
| `color.surface.input` | `#FFFFFF` @6% | `#0FFFFFFF` |
| `color.surface.glass` | `#1A2434` @60% | `#991A2434` |
| `color.surface.inverse` | `#FFFFFF` | `#FFFFFFFF` |
| `color.text.primary` | `#F5F7FA` | `#FFF5F7FA` |
| `color.text.secondary` | `#A9B4C2` | `#FFA9B4C2` |
| `color.text.tertiary` | `#7C8898` | `#FF7C8898` |
| `color.text.disabled` | `#4F5B6B` | `#FF4F5B6B` |
| `color.text.on-inverse` | `#0B111B` | `#FF0B111B` |
| `color.text.link` | `#8DBBFF` | `#FF8DBBFF` |
| `color.accent.primary` | `#FFFFFF` | `#FFFFFFFF` |
| `color.accent.secondary` | `#8EA6C1` | `#FF8EA6C1` |
| `color.interactive.focus` | `#6FA8FF` | `#FF6FA8FF` |
| `color.interactive.pressed` | `#FFFFFF` @10% | `#1AFFFFFF` |
| `color.interactive.hover` | `#FFFFFF` @6% | `#0FFFFFFF` |
| `color.interactive.selected` | `#6FA8FF` @16% | `#296FA8FF` |
| `color.border.subtle` | `#FFFFFF` @8% | `#14FFFFFF` |
| `color.border.default` | `#FFFFFF` @12% | `#1FFFFFFF` |
| `color.border.strong` | `#FFFFFF` @20% | `#33FFFFFF` |
| `color.border.highlight` | `#FFFFFF` @16% | `#29FFFFFF` |
| `color.divider` | `#FFFFFF` @6% | `#0FFFFFFF` |
| `color.success.main` | `#34D17A` | `#FF34D17A` |
| `color.success.container` | `#34D17A` @14% | `#2434D17A` |
| `color.success.on-container` | `#7BE8A8` | `#FF7BE8A8` |
| `color.warning.main` | `#F5A524` | `#FFF5A524` |
| `color.warning.container` | `#F5A524` @14% | `#24F5A524` |
| `color.warning.on-container` | `#FFC766` | `#FFFFC766` |
| `color.error.main` | `#FF5C5C` | `#FFFF5C5C` |
| `color.error.container` | `#FF5C5C` @14% | `#24FF5C5C` |
| `color.error.on-container` | `#FF8F8F` | `#FFFF8F8F` |
| `color.info.main` | `#5B9DFF` | `#FF5B9DFF` |
| `color.info.container` | `#5B9DFF` @14% | `#245B9DFF` |
| `color.info.on-container` | `#8DBBFF` | `#FF8DBBFF` |
| `color.scrim.dialog` | `#04070C` @64% | `#A304070C` |
| `color.scrim.sheet` | `#04070C` @56% | `#8F04070C` |
| `color.scrim.blocking` | `#04070C` @72% | `#B804070C` |

### 18.2 Gradient Tokens
| Token | Tipe | Parameter |
|---|---|---|
| `gradient.background.base` | Linear 180° | `#0B111B` 0% → `#070B12` 100% |
| `gradient.header.glow` | Radial c(40%, −8%) r=110%w | `#8FA3B8`@55% 0% → `#52667F`@38% 30% → `#243247`@22% 60% → `#070B12`@0% 100% |
| `gradient.ambient.bottom` | Radial c(100%, 105%) r=70%w | `#2A3D57`@18% → @0% |
| `gradient.background.hero` | Stack | base + header.glow (tinggi 58%) + ambient.bottom |
| `gradient.card.feature` | Linear 160° | `#FFFFFF`@9% → `#FFFFFF`@3% |
| `gradient.card.sheen` | Linear 180° 0–40% | `#FFFFFF`@10% → @0% |
| `gradient.glass.nav` | Linear 180° | `#1A2434`@55% → `#0B111B`@85% |
| `gradient.scrim.top` | Linear 180° | `#070B12`@85% → @0% |
| `gradient.scrim.bottom` | Linear 180° | `#070B12`@0% → @92% |
| `gradient.shimmer` | Linear 45° | `#FFFFFF`@6% → @12% → @6% |

### 18.3 Typography Tokens
Lihat tabel lengkap di §6.3 (nama token `typography.*` sama persis). Tambahan:

| Token | Nilai |
|---|---|
| `font.family.primary` | Inter (fallback Roboto Flex, Roboto) |
| `font.family.mono` | JetBrains Mono (fallback Roboto Mono) |
| `font.weight.regular / medium / semibold / bold` | 400 / 500 / 600 / 700 |
| `font.feature.numeric` | `"tnum"` |

### 18.4 Spacing Tokens
| Token | dp | Token | dp |
|---|---|---|---|
| `spacing.0` | 0 | `spacing.5` | 20 |
| `spacing.0_5` | 2 | `spacing.6` | 24 |
| `spacing.1` | 4 | `spacing.8` | 32 |
| `spacing.2` | 8 | `spacing.10` | 40 |
| `spacing.3` | 12 | `spacing.12` | 48 |
| `spacing.4` | 16 | `spacing.16` | 64 |

Semantic: `layout.screen-padding` = 20 · `layout.section-gap` = 32 · `layout.card-gap` = 12/16 · `layout.card-padding` = 16 · `layout.form-gap` = 16.

### 18.5 Radius Tokens
| Token | dp |
|---|---|
| `radius.none` | 0 |
| `radius.xs` | 8 |
| `radius.sm` | 12 |
| `radius.md` | 16 |
| `radius.lg` | 20 |
| `radius.xl` | 28 |
| `radius.pill` | 999 |
| `radius.circle` | 50% |

Semantic: `radius.card`=20 · `radius.button`=16 · `radius.input`=16 · `radius.dialog`=28 · `radius.sheet`=28 · `radius.icon-container`=12 · `radius.chip`=999.

### 18.6 Elevation & Shadow Tokens
| Token | Shadow (x y blur spread color) |
|---|---|
| `elevation.none` | — |
| `elevation.card` | — (border + highlight) |
| `elevation.raised` | `0 4 16 0 #000000@28%` |
| `elevation.menu` | `0 8 24 0 #000000@36%` |
| `elevation.sheet` | `0 -8 32 0 #000000@40%` |
| `elevation.dialog` | `0 16 48 0 #000000@48%` |
| `shadow.glow.focus` | `0 0 12 0 #6FA8FF@35%` |
| `shadow.glow.status` | `0 0 10 0 <status>@25%` |

### 18.7 Opacity Tokens
| Token | Nilai |
|---|---|
| `opacity.disabled.content` | 0.38 |
| `opacity.disabled.container` | 0.12 |
| `opacity.pressed` | 0.10 |
| `opacity.hover` | 0.06 |
| `opacity.card` | 0.05 |
| `opacity.card-strong` | 0.08 |
| `opacity.glass` | 0.60 |
| `opacity.scrim.dialog` | 0.64 |
| `opacity.divider` | 0.06 |
| `opacity.border.default` | 0.12 |

### 18.8 Icon Size Tokens
`icon.size.xs`=16 · `sm`=20 · `md`=24 · `lg`=32 · `xl`=48 · `2xl`=56 · `hero`=96 · `icon.stroke`=1.75 · `icon.container.default`=40

### 18.9 Component Size Tokens
| Token | dp |
|---|---|
| `size.touch-target.min` | 48 |
| `size.button.large` | 52 |
| `size.button.medium` | 44 |
| `size.button.small` | 36 |
| `size.icon-button.glass` | 44 |
| `size.fab` | 56 |
| `size.input` | 56 |
| `size.search` | 48 |
| `size.list-item.single` | 56 |
| `size.list-item.double` | 72 |
| `size.chip` | 32 |
| `size.chip.status` | 24 |
| `size.badge.dot` | 8 |
| `size.badge.numeric` | 20 |
| `size.avatar.sm / md / lg / xl` | 32 / 40 / 56 / 96 |
| `size.switch` | 52 × 32 |
| `size.checkbox` / `size.radio` | 24 |
| `size.top-app-bar` | 56 |
| `size.bottom-nav` | 72 |
| `size.nav-rail` | 80 |
| `size.tab` | 48 |
| `size.progress.linear` | 4 |
| `size.sheet.handle` | 36 × 4 |
| `size.dialog.width.min / max` | 280 / 360 |
| `size.glass.blur` | 24 |

### 18.8 Animation Tokens
Lihat §14.2 (`animation.duration.*`, `animation.easing.*`). Tambahan: `animation.scale.press` = 0.98; `animation.stagger` = 30 ms; `animation.shimmer.duration` = 1400 ms.

### 18.9 Border Tokens
`border.hairline`=0.5 · `border.thin`=1 · `border.medium`=1.5 · `border.thick`=2 · `divider.thickness`=1 · `border.dashed.pattern`=6/6.

---

## 19. Android Native Implementation Guidelines

> Bagian ini bersifat **netral teknologi** (Compose atau XML). Keputusan A7 belum ditetapkan; tidak ada kode aplikasi pada dokumen ini, hanya pemetaan nilai.

### 19.1 Prioritas
1. Identitas visual = dokumen ini (bukan default Material 3).
2. Perilaku & aksesibilitas = standar Android modern / Material 3 (predictive back, insets, semantics).
3. Komponen = spesifikasi §10.
4. Realistis untuk native, termasuk perangkat low-end.

### 19.2 Pemetaan ke Material 3
| Konsep M3 | Pemetaan PAPIC Vault |
|---|---|
| `colorScheme.background` | `color.background.primary` |
| `surface` | `color.surface.primary` |
| `onSurface` | `color.text.primary` |
| `onSurfaceVariant` | `color.text.secondary` |
| `primary` | `color.accent.primary` (`#FFFFFF`) |
| `onPrimary` | `color.text.on-inverse` |
| `secondary` | `color.accent.secondary` |
| `outline` | `color.border.default` |
| `outlineVariant` | `color.border.subtle` |
| `error` / `onError` | `color.error.main` / `#FFFFFF` |
| `surfaceContainer*` | `surface.card` / `surface.card-strong` / `surface.modal` |
| `scrim` | `color.scrim.dialog` |
| Typography roles | Dipetakan dari `typography.*` (display/headline/title/body/label) |
| Shapes (small/medium/large/extraLarge) | 12 / 16 / 20 / 28 |

Mode: **Dark-only**. **Matikan dynamic color (Material You)** agar identitas konsisten.

### 19.3 Implementasi Token
| Aspek | Compose | XML/View |
|---|---|---|
| Warna | `Color(0xFF...)` dalam `PapicColors`; semantic di `CompositionLocal` | `colors.xml` (ARGB), tema `Theme.Papic` |
| Dimensi | `Dp`/`TextUnit` dalam `PapicSpacing`, `PapicSizes` | `dimens.xml` (`dp`, `sp`) |
| Tipografi | `Typography`/`TextStyle` + font `Inter` di `res/font` | `TextAppearance.Papic.*` |
| Bentuk | `Shapes(RoundedCornerShape(...))` | `ShapeAppearance.Papic.*` |
| Gradient | `Brush.radialGradient` / `linearGradient` | `<gradient>` drawable / `GradientDrawable` |
| Blur | `Modifier.blur` / `RenderEffect` (API 31+) | `RenderEffect` pada `View` (API 31+) |
| Motion | `tween(durationMillis, easing = CubicBezierEasing(...))` | `Interpolator` (`PathInterpolator`) |

### 19.4 Konfigurasi Platform
- `minSdk` direkomendasikan ≥ 26; targetkan SDK terbaru.
- Blur API 31+, **fallback solid** di bawahnya (§9.3).
- `enableEdgeToEdge()`; `WindowCompat.setDecorFitsSystemWindows(false)`.
- Predictive back: `android:enableOnBackInvokedCallback="true"`.
- Splash: Android 12 SplashScreen API, background `#070B12`, ikon monokrom putih, tanpa animasi panjang (≤ 500 ms).
- Ikon launcher: adaptive icon (foreground putih/steel-blue di background `#070B12`) + **themed icon (monochrome)**.
- Status/nav bar: transparan, ikon terang.
- `android:windowBackground` = `#070B12` untuk mencegah kilatan putih saat start.
- Tema sistem terang diabaikan (dark-only), tetapi aplikasi tetap menghormati pengaturan aksesibilitas.

### 19.4.1 Performa
- Gradient hero digambar **sekali** (cache bitmap/`drawWithCache`); hindari recomposition gradient.
- Maks. 2 blur aktif; nonaktifkan blur pada list scroll cepat bila drop frame.
- Hindari overdraw: kartu translusen bertumpuk > 2 lapis dilarang.
- `LazyColumn` dengan `key`; gambar dengan Coil/Glide + placeholder.
- Skeleton dengan `graphicsLayer`/alpha.

### 19.5 Struktur Modul Rekomendasi
Pisahkan **design system** sebagai modul tersendiri (`:designsystem`) yang berisi token, tema, dan komponen; fitur hanya mengonsumsi komponen ini. Tidak ada nilai desain hardcode di modul fitur.

### 19.6 Konten & Lokalisasi
- Bahasa UI default: **Bahasa Indonesia** (konfirmasi); semua string di `strings.xml`.
- Format tanggal/angka mengikuti locale.
- Teks bisa memanjang 30–40% saat lokalisasi; hindari lebar tetap.

---

## 20. Design Consistency Rules

### 20.1 Status Dokumen
**`design.md` adalah Single Source of Truth (SSOT)** untuk seluruh keputusan desain UI/UX PAPIC Vault. Jika ada konflik antara gaya UI lama (Web App) dan standar ini, **standar ini menang** dalam proses migrasi, **tanpa mengubah fungsi atau logika bisnis**.

### 20.2 Aturan Wajib (Enforcement)
| # | Aturan |
|---|---|
| R1 | **Dilarang** membuat warna baru di luar §4/§18.1. |
| R2 | **Dilarang** ukuran font di luar `typography.*` tanpa alasan terdokumentasi dan persetujuan. |
| R3 | **Dilarang** spacing di luar skala `spacing.*` (grid 4 dp). |
| R4 | **Dilarang** radius di luar `radius.*`. |
| R5 | **Dilarang** gradient baru yang bertentangan dengan §5; gradient hanya pada elemen yang diizinkan. |
| R6 | **Dilarang** mencampur gaya ikon / library ikon (§13). |
| R7 | **Dilarang** komponen duplikat berbeda tampilan; gunakan komponen design system. |
| R8 | Semua modal, dialog, sheet mengikuti §11; semua notifikasi mengikuti §12. |
| R9 | Semua layar mengikuti §7 (padding, insets) & gradient hero §5 sesuai varian. |
| R10 | Semua komponen mendukung state: default, pressed, focused, disabled (+ loading/error bila relevan). |
| R11 | Semua desain baru mengikuti identitas visual (§3) dan batas efek (§2.5). |
| R12 | Semua target sentuh ≥ 48 dp; kontras sesuai §17. |
| R13 | Status tidak boleh hanya warna. |
| R14 | Tidak ada nilai desain hardcoded di layar/fitur; **selalu token**. |
| R15 | Tidak ada gaya "web" (hamburger, hover-only, tabel lebar, breadcrumb). |
| R16 | Aksi utama putih solid maksimal 1 per layar. |
| R17 | Aksi destruktif memakai fill/teks error + dialog konfirmasi bila tidak dapat diurungkan. |
| R18 | Animasi sesuai §14; hormati reduced motion. |

### 20.3 Prosedur Perubahan Token
1. Ajukan kebutuhan (layar, alasan, alternatif token yang sudah ada diuji).
2. Perbarui `design.md` (versi + changelog) **sebelum** implementasi.
3. Pastikan tidak ada konflik/duplikasi.
4. Terapkan di modul design system; audit penggunaan.

### 20.4 Penyelesaian Konflik
| Konflik | Keputusan |
|---|---|
| Desain lama vs standar baru | Standar baru |
| Efek visual vs keterbacaan | Keterbacaan |
| Tampilan Material default vs identitas | Identitas visual (perilaku tetap Android) |
| Estetika vs aksesibilitas | Aksesibilitas |
| Ambiguitas | Pilih aturan paling spesifik; jika tetap ambigu, tandai sebagai keputusan yang perlu dikonfirmasi — jangan mengarang |

### 20.5 Changelog
| Versi | Catatan |
|---|---|
| 1.1.0 | Konfirmasi tabel audit A1–A9 sesuai `docs/PRD.md`; penambahan standar komponen keamanan brankas (§10.31–§10.35: PIN Keypad, Recovery Phrase Grid, Secret Field Card, Family Profile Card, Lock Screen & Privacy Veil) |
| 1.0.0 | Rilis awal berdasarkan referensi mockup; audit proyek belum dapat dilakukan (lihat §1.3) |

---

## 21. Quality Control & Design Checklist

### 21.1 Checklist per Layar
- [ ] Menggunakan `gradient.background.hero` dengan varian tepat (§5.3).
- [ ] Edge-to-edge benar; insets status/nav/IME/cutout tertangani.
- [ ] Screen padding 20 dp (compact) dan alignment konsisten.
- [ ] Maksimal 1 hero statement dan 1 tombol primer.
- [ ] Hirarki tipografi jelas (≤ 3 level per kartu).
- [ ] Semua nilai dari token (tanpa hardcode).
- [ ] Spacing mengikuti grid 4 dp; section gap 32 dp.
- [ ] Teks terbaca di atas gradient (≥ 4.5:1).
- [ ] Efek dalam batas §2.5 (blur ≤ 2, glow ≤ 1).

### 21.2 Checklist per Komponen
- [ ] Dimensi, radius, padding, tipografi sesuai §10.
- [ ] State: default, pressed, focused, disabled (+loading/error).
- [ ] Touch target ≥ 48 dp.
- [ ] Ikon dari library yang sama; ukuran standar.
- [ ] Label aksesibilitas (contentDescription/role/state).
- [ ] Teruji pada skala font 200%.

### 21.3 Checklist Modal & Notifikasi
- [ ] Pola tepat (dialog vs sheet vs modal) §11.1.
- [ ] Overlay, radius, padding, animasi sesuai spesifikasi.
- [ ] Back / outside tap sesuai matriks.
- [ ] Aksi destruktif memakai varian destruktif.
- [ ] Snackbar tidak menutupi aksi penting; durasi tepat.
- [ ] Status dengan ikon + teks.

### 21.4 Checklist Navigasi & Platform
- [ ] Predictive back aktif; back stack benar.
- [ ] Keyboard tidak menutupi field; IME action tepat.
- [ ] Izin diminta kontekstual dengan rationale.
- [ ] Bottom nav 3–5 item; state tab dipertahankan.
- [ ] Tidak ada pola web yang terbawa.

### 21.5 Checklist Aksesibilitas
- [ ] TalkBack: urutan fokus, heading, deskripsi, state.
- [ ] Kontras teks & komponen terverifikasi.
- [ ] Reduced motion & hemat daya (fallback blur) teruji.
- [ ] Status tidak hanya warna.
- [ ] Tidak ada tampilan yang rusak pada font 200% & display size besar.

### 21.6 Checklist Perangkat & Performa
- [ ] Diuji pada lebar 320/360/412/480 dp dan ≥ 1 perangkat low-end.
- [ ] Landscape & foldable (bila relevan) tidak rusak.
- [ ] Frame rate stabil saat scroll; tidak ada overdraw berlebihan.
- [ ] Tidak ada kilatan putih saat start/transisi.

### 21.7 Definition of Done (Desain → Implementasi)
Sebuah layar dinyatakan **sesuai design system** bila: seluruh checklist 21.1–21.6 terpenuhi, tidak ada pelanggaran R1–R18, dan tidak ada nilai desain di luar token.

---

*Akhir dokumen — PAPIC Vault Native Android Design System v1.0.0*
