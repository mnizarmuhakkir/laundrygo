# PRD — LaundryGo Mobile App

**Versi:** 1.0  
**Jenis dokumen:** Product Requirements Document  
**Platform:** Android  
**Teknologi:** Flutter + Dart  
**Ruang lingkup:** Implementasi antarmuka dan navigasi (Tugas 3)

## 1. Deskripsi Produk

LaundryGo adalah aplikasi mobile untuk membantu pengguna memesan layanan laundry jemput-antar dengan alur yang sederhana. Pengguna dapat memilih layanan, mengisi pesanan, melihat status laundry, dan memeriksa riwayat pesanan.

PRD ini disusun berdasarkan proposal LaundryGo dan instruksi Tugas 3 yang berfokus pada implementasi antarmuka serta navigasi antarhalaman, bukan pengembangan aplikasi produksi dengan backend lengkap.

## 2. Tujuan Aplikasi

- Menghasilkan aplikasi Android yang dapat dijalankan.
- Menampilkan antarmuka yang rapi dan konsisten.
- Mengimplementasikan navigasi antarhalaman.
- Menyediakan interaksi sederhana pada tombol, formulir, dan menu.
- Menjadi dasar pengembangan fitur yang lebih lengkap pada masa mendatang.

## 3. Target Pengguna

- Mahasiswa
- Anak kos
- Pekerja yang sibuk

## 4. Ruang Lingkup

### 4.1 Termasuk dalam versi ini

- Enam halaman aplikasi.
- Navigasi antarhalaman.
- Formulir pemesanan.
- Estimasi harga sederhana.
- Status pesanan contoh.
- Riwayat pesanan menggunakan data dummy.
- Profil pengguna.
- Validasi input sederhana.

### 4.2 Tidak termasuk dalam versi ini

- Backend dan REST API.
- Database online.
- Autentikasi sungguhan.
- Pelacakan GPS real-time.
- Push notification.
- Payment gateway.
- Dashboard admin atau mitra laundry.

Data pesanan pada versi ini menggunakan data dummy atau penyimpanan lokal sederhana. Aplikasi tetap dapat didemonstrasikan tanpa server.

## 5. Rincian Halaman

### 5.1 Halaman Login dan Registrasi

**Tujuan:** Menjadi halaman awal saat pengguna membuka aplikasi.

**Komponen antarmuka:**
- Logo dan nama LaundryGo.
- Teks sambutan.
- Input email atau nomor HP.
- Input password.
- Tombol **Masuk**.
- Tautan **Buat Akun**.

**Interaksi:**
- Tombol Masuk memeriksa input secara sederhana lalu mengarahkan pengguna ke Home.
- Tombol Buat Akun membuka formulir registrasi.
- Registrasi bersifat simulasi dan tidak membutuhkan server.

### 5.2 Halaman Home (Beranda)

**Tujuan:** Menampilkan layanan utama dan menjadi pusat navigasi aplikasi.

**Komponen antarmuka:**
- Sapaan kepada pengguna.
- Banner promo atau layanan unggulan.
- Kartu layanan Cuci, Cuci + Setrika, dan Express.
- Tombol **Pesan Sekarang**.
- Ringkasan status pesanan terakhir.
- Bottom navigation: Home, Pesanan, Riwayat, dan Profil.

**Interaksi:**
- Memilih layanan membuka halaman Pemesanan dengan jenis layanan terpilih.
- Tombol Pesan Sekarang membuka formulir pemesanan.
- Menu navigasi membuka halaman terkait.

### 5.3 Halaman Pemesanan Laundry

**Tujuan:** Memungkinkan pengguna mengisi pesanan laundry secara sederhana.

**Komponen antarmuka:**
- Pilihan jenis layanan.
- Input perkiraan berat cucian dalam kilogram.
- Input alamat penjemputan.
- Pilihan jadwal penjemputan.
- Ringkasan biaya.
- Tombol **Buat Pesanan**.
- Tombol Kembali.

**Interaksi:**
- Pengguna dapat mengisi dan mengubah formulir.
- Estimasi harga dihitung berdasarkan jenis layanan dan berat.
- Tombol Buat Pesanan memvalidasi input dan menampilkan konfirmasi.
- Pesanan yang berhasil dibuat dapat ditampilkan di Tracking dan Riwayat selama aplikasi berjalan.

**Contoh aturan harga untuk simulasi:**
- Cuci saja: Rp6.000/kg.
- Cuci + setrika: Rp8.000/kg.
- Biaya jemput-antar: Rp5.000.

Harga tersebut adalah nilai contoh untuk implementasi, bukan tarif yang terhubung dengan mitra sungguhan. Tarif Express dapat ditentukan sebagai tambahan jika diperlukan.

### 5.4 Halaman Tracking Pesanan

**Tujuan:** Menampilkan perkembangan status pesanan laundry.

**Komponen antarmuka:**
- Nomor pesanan contoh.
- Nama layanan dan berat cucian.
- Alamat penjemputan.
- Ringkasan harga.
- Timeline status pesanan.
- Tombol **Kembali ke Home**.

**Tahapan status:**
1. Pesanan dibuat.
2. Dijemput.
3. Dicuci.
4. Disetrika.
5. Diantar atau selesai.

**Interaksi:**
- Halaman menampilkan status pesanan yang dipilih.
- Status menggunakan data simulasi, bukan pelacakan kurir real-time.
- Tombol kembali mengarahkan pengguna ke Home.

### 5.5 Halaman Riwayat Pesanan

**Tujuan:** Menampilkan daftar pesanan sebelumnya dan pesanan yang sedang berlangsung.

**Komponen antarmuka:**
- Judul Riwayat Pesanan.
- Daftar kartu pesanan.
- Nomor dan tanggal pesanan.
- Jenis layanan dan berat.
- Total biaya.
- Label status, misalnya Diproses atau Selesai.
- Tombol **Lihat Detail**.

**Interaksi:**
- Pengguna memilih salah satu pesanan.
- Tombol Lihat Detail membuka Tracking untuk pesanan tersebut.
- Pesanan yang baru dibuat dapat muncul di daftar riwayat.

Data riwayat dapat disimpan sementara selama aplikasi berjalan. Penyimpanan permanen belum menjadi kebutuhan versi ini.

### 5.6 Halaman Profil Pengguna

**Tujuan:** Menampilkan informasi dasar pengguna dan opsi keluar dari aplikasi.

**Komponen antarmuka:**
- Foto atau ikon profil.
- Nama pengguna.
- Email atau nomor HP.
- Tombol **Edit Profil**.
- Menu **Bantuan** atau **Tentang LaundryGo**.
- Tombol **Keluar**.

**Interaksi:**
- Edit Profil membuka formulir sederhana atau dialog pengeditan.
- Tentang LaundryGo menampilkan informasi singkat aplikasi.
- Tombol Keluar mengarahkan pengguna kembali ke Login.

## 6. Alur Navigasi

Alur utama aplikasi:

1. Login atau Registrasi → Home.
2. Home → Pemesanan.
3. Pemesanan → Tracking Pesanan setelah pesanan dibuat.
4. Home → Riwayat Pesanan.
5. Riwayat Pesanan → Tracking Pesanan untuk melihat detail.
6. Home → Profil Pengguna.
7. Profil Pengguna → Login melalui tombol Keluar.

Navigasi utama pada halaman setelah login menggunakan bottom navigation yang memuat Home, Pesanan, Riwayat, dan Profil. Menu Pesanan dapat membuka formulir pemesanan.

## 7. Ketentuan Desain Antarmuka

| Elemen | Ketentuan |
|---|---|
| Warna utama | Biru |
| Warna pendukung | Putih dan abu-abu muda |
| Gaya desain | Minimalis, bersih, modern |
| Tombol utama | Biru dengan teks putih |
| Kartu layanan | Sudut membulat dan ikon sederhana |
| Navigasi | Bottom navigation pada halaman utama |
| Tipografi | Mudah dibaca dan konsisten |
| Responsivitas | Menyesuaikan ukuran layar Android |

## 8. Data dan Perilaku Aplikasi

- Data pengguna dan pesanan dapat menggunakan data dummy.
- Formulir pemesanan perlu melakukan validasi input dasar.
- Estimasi harga dihitung di aplikasi berdasarkan layanan dan berat.
- Pesanan baru dapat ditampilkan di Tracking dan Riwayat selama sesi aplikasi.
- Status tracking bersifat simulasi.
- Tidak diperlukan koneksi backend untuk mendemonstrasikan fitur dalam lingkup ini.

## 9. Kriteria Penerimaan

Aplikasi dianggap memenuhi kebutuhan versi ini apabila:

- [ ] Aplikasi dapat dijalankan di emulator atau perangkat Android.
- [ ] Keenam halaman sudah dibuat.
- [ ] Navigasi antarhalaman berfungsi.
- [ ] Formulir pemesanan dapat diisi dan divalidasi.
- [ ] Estimasi harga sederhana berfungsi.
- [ ] Pesanan contoh dapat dilihat di Tracking dan Riwayat.
- [ ] Profil dan tombol Keluar berfungsi.
- [ ] Tampilan antarmuka konsisten dan mudah digunakan.
- [ ] Laporan PDF berisi penjelasan dan screenshot implementasi.

## 10. Di Luar Ruang Lingkup

Untuk menjaga pengerjaan tetap sederhana, versi ini tidak mencakup backend Laravel, database MySQL, integrasi pembayaran, tracking GPS sungguhan, dashboard mitra, maupun pengembangan ulang website company profile. Website company profile tetap menjadi bagian terpisah dari proposal LaundryGo.

## 11. Rencana Implementasi Singkat

1. Membuat proyek Flutter.
2. Membuat tema warna dan komponen UI dasar.
3. Membuat keenam halaman.
4. Menghubungkan navigasi antarhalaman.
5. Menambahkan formulir, estimasi harga, dan data dummy.
6. Menguji aplikasi pada emulator atau perangkat Android.
7. Mengambil screenshot dan menyusun laporan PDF.

---

**Ringkasan:** LaundryGo versi Tugas 3 adalah aplikasi Flutter Android dengan enam halaman utama, navigasi yang berfungsi, serta interaksi sederhana berbasis data dummy. Fokusnya adalah implementasi antarmuka dan navigasi, bukan backend atau sistem produksi.
