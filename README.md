# LaundryGo – Aplikasi Pemesanan Laundry Jemput-Antar

**LaundryGo** adalah aplikasi mobile Android untuk pemesanan layanan laundry jemput-antar secara digital. Pengguna dapat memilih jenis layanan laundry, memperkirakan berat cucian dengan kalkulasi biaya otomatis, melampirkan foto cucian melalui kamera atau galeri, memantau status perkembangan cucian secara bertahap, serta menghubungi kurir langsung melalui WhatsApp.

---

## Informasi Aplikasi

| Keterangan | Detail |
|---|---|
| **Nama Aplikasi** | LaundryGo |
| **Versi** | `1.0` (`versionCode: 1`) |
| **Package / Application ID** | `com.aistudio.laundrygo.kxpzq` |
| **Minimum Android** | Android 7.0 Nougat (API Level 24) |
| **Target SDK** | Android API Level 36 |
| **Platform Distribusi** | GitHub Releases (`LaundryGo-v1.0.0.apk`) |

## Identitas Pengembang

- **Nama:** M. Nizar Muhakkir
- **Program Studi:** Teknologi Informasi
- **Fakultas:** Sains dan Teknologi
- **Institusi:** Universitas Islam Negeri (UIN) Walisongo Semarang

---

## Fitur Utama

1. **Beranda & Rekomendasi Cuaca Real-time**
   - Menampilkan informasi cuaca terkini Kota Semarang melalui integrasi REST API publik **Open-Meteo** (`https://api.open-meteo.com/`).
   - Memberikan rekomendasi layanan otomatis berdasarkan kondisi cuaca (misalnya rekomendasi Cuci + Setrika saat cerah atau Express saat hujan).
2. **Formulir Pemesanan Laundry**
   - Pilihan layanan laundry (Cuci + Setrika, Cuci Kering, Express, dll.) dengan perhitungan subtotal, ongkos jemput-antar, dan total biaya secara real-time.
   - Penambahan/pengurangan perkiraan berat cucian dan pemilihan jadwal penjemputan.
3. **Integrasi Kamera & Galeri**
   - Pengambilan foto pakaian cucian langsung menggunakan kamera perangkat atau memilih dari galeri untuk verifikasi pesanan.
   - Path foto disimpan secara persisten di penyimpanan lokal perangkat.
4. **Pelacakan Pesanan & Kontak Kurir**
   - Timeline status perkembangan laundry 5 tahap beserta tampilan foto cucian yang dilampirkan.
   - Tombol **Hubungi Kurir** yang langsung mengarahkan ke WhatsApp (`wa.me`).
5. **Riwayat Pesanan & Profil Pengguna**
   - Daftar riwayat seluruh pesanan yang tersimpan secara lokal menggunakan **Room / SQLite**.
   - Pengelolaan profil dan alamat penjemputan pengguna.

---

## Teknologi yang Digunakan

- **Bahasa Pemrograman:** Kotlin
- **Antarmuka (UI):** Jetpack Compose & Material Design 3
- **Arsitektur:** MVVM (`LaundryViewModel`, `LaundryRepository`)
- **Penyimpanan Lokal:** Room Database (SQLite)
- **Integrasi API:** Open-Meteo Public Weather API (`HttpURLConnection` + `org.json`)
- **Fitur Perangkat:** Kamera (`ActivityResultContracts.TakePicture` + `FileProvider`), Galeri (`GetContent`), dan Intent WhatsApp (`ACTION_VIEW`)
- **Build System & IDE:** Gradle (Kotlin DSL) & Android Studio

---

## Petunjuk Instalasi (APK Release)

1. Buka halaman **Releases** pada repository ini, lalu unduh file **`LaundryGo-v1.0.0.apk`** pada release `v1.0.0`.
2. Jika sebelumnya pernah menginstal versi *debug*, **uninstall** terlebih dahulu aplikasi versi debug tersebut.
3. Buka file `LaundryGo-v1.0.0.apk` di perangkat Android Anda.
4. Jika muncul peringatan keamanan, aktifkan izin **Instal dari sumber tidak dikenal (*Install unknown apps*)**.
5. Tekan **Instal**, tunggu hingga selesai, lalu buka aplikasi **LaundryGo**.

---

## Kebijakan Privasi Singkat

LaundryGo tidak mengumpulkan atau mengirim data pribadi pengguna ke server pihak ketiga. Data pesanan, alamat, dan foto cucian disimpan secara lokal di perangkat pengguna. Aplikasi hanya mengakses layanan eksternal **Open-Meteo** untuk mengambil data cuaca publik tanpa data identitas pengguna, serta membuka tautan WhatsApp hanya ketika pengguna menekan tombol hubungi kurir.
