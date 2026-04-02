# FinnerAI - Antarmuka AI Minimalis untuk Android

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green.svg" />
  <img src="https://img.shields.io/badge/Language-Kotlin-blue.svg" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-orange.svg" />
  <img src="https://img.shields.io/badge/API-OpenAI-purple.svg" />
  <img src="https://img.shields.io/badge/Min%20SDK-26-red.svg" />
</p>

## Tentang FinnerAI

**FinnerAI** adalah aplikasi Android AI chat yang elegan dan minimalis, menyerupai fungsionalitas ChatGPT namun dioptimalkan khusus untuk pengguna seluler. Dibangun dengan Kotlin + Jetpack Compose.

---

## Fitur Utama

### Chat AI
- Bubble chat AI (putih bersih) dan pengguna (abu-abu muda) dengan bayangan lembut
- Auto-scroll ke pesan terbaru
- Garis pemisah tipis antar pesan
- Indikator loading animasi (3 titik bergerak)
- Format teks markdown sederhana (bold, bullet, heading)

### Aksi pada Bubble AI
- **Salin** - Salin teks ke clipboard
- **Regenerate** - Buat ulang respons AI
- **Bagikan** - Bagikan pesan ke aplikasi lain
- **Suka / Tidak Suka** - Beri rating respons

### Input Chat
- Textarea auto-resize (hingga 6 baris)
- Tombol kirim (segitiga) → berubah jadi kotak saat loading
- **Upload File** - Dokumen, PDF, teks, dll.
- **Upload Gambar** - JPG, PNG, GIF, WebP
- **Buka Kamera** - Ambil foto langsung
- **Mikrofon** - Input suara (Speech-to-Text Bahasa Indonesia)
- Preview thumbnail file yang diunggah

### Sidebar Navigasi
- Buka/tutup dengan animasi slide
- Tombol "Chat Baru" dengan konfirmasi
- Pencarian riwayat chat real-time
- Daftar riwayat chat (scroll aktif setelah 5 item)
- Hapus riwayat per chat dengan konfirmasi
- Navigasi ke Pengaturan, Profil, Aktivitas

### Halaman Sambutan
- Tampil saat belum ada riwayat chat
- Judul besar "Apa yang bisa saya bantu?"
- 4 tombol kapsul: Buat Gambar, Rangkum Teks, Buatkan Rencana, Lainnya
- Saran chat cerdas berdasarkan riwayat interaksi

### Pengaturan
- **API Key** - Input manual dengan toggle show/hide, simpan ke DataStore
- **Model AI** - Pilih dari 9 model atau gunakan routing otomatis
- **Routing Otomatis** - Pilih model terbaik berdasarkan jenis pertanyaan
- **Tampilan Teks** - Gaya, ukuran, bahasa
- **Tema** - Terang, Gelap, Ikuti Sistem, Kustom (6 pilihan warna)
- **Notifikasi** - Toggle per jenis notifikasi

### Profil Pengguna
- Upload foto profil dari galeri
- Edit nama dan email
- Simpan ke DataStore lokal

### Riwayat Aktivitas
- Daftar semua percakapan dikelompokkan per tanggal
- Pencarian percakapan
- Hapus percakapan individual

---

## Routing Model Otomatis

| Jenis Pertanyaan | Model Dipilih |
|---|---|
| Gambar/foto/visual | GPT-4o |
| Kode/debug/algoritma | GPT-4 Turbo |
| Penulisan kreatif | GPT-4o |
| Pertanyaan singkat | GPT-4o Mini |
| Umum | GPT-4o |

---

## Cara Build & Install

### Prasyarat
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17
- Android SDK 35
- Gradle 8.7

### Langkah Build

```bash
# Clone / buka project di Android Studio
cd FinnerAI

# Build debug APK
./gradlew assembleDebug

# APK tersedia di:
# app/build/outputs/apk/debug/app-debug.apk
```

### Install ke Perangkat

```bash
# Via ADB
adb install app/build/outputs/apk/debug/app-debug.apk

# Atau transfer APK ke perangkat dan install manual
# (Aktifkan "Install dari sumber tidak dikenal" di Pengaturan)
```

---

## Konfigurasi API Key

1. Buka aplikasi FinnerAI
2. Ketuk ikon menu (☰) di pojok kiri atas
3. Pilih **Pengaturan**
4. Masukkan API Key OpenAI Anda (format: `sk-...`)
5. Ketuk **Simpan API Key**

Dapatkan API Key di: https://platform.openai.com/api-keys

---

## Struktur Project

```
FinnerAI/
├── app/src/main/
│   ├── java/com/finnerai/app/
│   │   ├── MainActivity.kt
│   │   ├── data/
│   │   │   ├── model/Models.kt          # Data models + ModelRouter
│   │   │   └── repository/
│   │   │       ├── ChatRepository.kt    # SharedPreferences chat storage
│   │   │       ├── OpenAIRepository.kt  # OpenAI API calls
│   │   │       └── SettingsRepository.kt # DataStore settings
│   │   ├── viewmodel/
│   │   │   └── ChatViewModel.kt         # Business logic
│   │   └── ui/
│   │       ├── theme/
│   │       │   ├── Theme.kt             # Color scheme
│   │       │   └── Typography.kt        # Font styles
│   │       ├── components/
│   │       │   ├── SvgIcons.kt          # Custom Canvas icons
│   │       │   ├── ChatBubble.kt        # Message bubbles
│   │       │   ├── ChatInput.kt         # Input area + file upload
│   │       │   └── Sidebar.kt           # Navigation sidebar
│   │       └── screens/
│   │           ├── ChatScreen.kt        # Main chat screen
│   │           ├── WelcomeScreen.kt     # Welcome/empty state
│   │           ├── SettingsScreen.kt    # Settings page
│   │           ├── ProfileScreen.kt     # User profile
│   │           ├── HistoryScreen.kt     # Chat history
│   │           └── Navigation.kt        # NavHost setup
│   └── res/
│       ├── values/strings.xml
│       ├── values/themes.xml
│       └── xml/
│           ├── file_paths.xml
│           └── network_security_config.xml
└── gradle/
    └── libs.versions.toml               # Dependency catalog
```

---

## Teknologi

| Teknologi | Versi | Kegunaan |
|---|---|---|
| Kotlin | 2.0.0 | Bahasa pemrograman |
| Jetpack Compose | BOM 2024.08 | UI framework |
| Material3 | Latest | Design system |
| Navigation Compose | 2.7.7 | Navigasi antar layar |
| OkHttp | 4.12.0 | HTTP client untuk OpenAI API |
| Gson | 2.11.0 | JSON parsing |
| Coil | 2.7.0 | Image loading |
| DataStore | 1.1.1 | Penyimpanan settings |
| Accompanist Permissions | 0.34.0 | Runtime permissions |
| Coroutines | 1.8.1 | Async operations |

---

## Desain

- **Warna Utama**: `#007BFF` (Biru)
- **Bubble AI**: `#FFFFFF` dengan shadow `rgba(0,0,0,0.1)`
- **Bubble User**: `#F0F0F0` dengan shadow `rgba(0,0,0,0.15)`
- **Pemisah**: `#E0E0E0`
- **Font**: System SansSerif (setara Inter/Poppins di Android)
- **Border Radius**: 10dp untuk bubble, 12-16dp untuk card
- **Ikon**: Custom Canvas (SVG-style, tanpa library ikon eksternal)

---

## Lisensi

MIT License - Bebas digunakan dan dimodifikasi.
