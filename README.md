<p align="center">
  <img src="docs/logo.png" alt="Logo Saku" width="132" />
</p>

<h1 align="center">Saku</h1>

<p align="center">
  <strong>Catatan keuangan pribadi yang rapi, hangat, dan sepenuhnya offline.</strong><br />
  Pemasukan, pengeluaran, transfer antar dompet, anggaran bulanan, dan laporan dalam satu aplikasi Android berbahasa Indonesia.
</p>

<p align="center">
  <a href="https://github.com/Lowwhere/Saku/stargazers">
    <img src="https://img.shields.io/github/stars/Lowwhere/Saku?style=for-the-badge&logo=github&label=Stars&labelColor=19110F&color=F7A79D" alt="GitHub Stars" />
  </a>
  <a href="https://github.com/Lowwhere/Saku/releases/latest">
    <img src="https://img.shields.io/github/downloads/Lowwhere/Saku/total?style=for-the-badge&logo=android&label=Download&labelColor=19110F&color=F7A79D" alt="Total Download" />
  </a>
  <a href="https://github.com/Lowwhere/Saku/releases/latest">
    <img src="https://img.shields.io/github/v/release/Lowwhere/Saku?style=for-the-badge&logo=github&label=Release&labelColor=19110F&color=F7A79D" alt="Release Terbaru" />
  </a>
  <a href="https://www.virustotal.com/gui/file/1379deede7b74b536f913e9f597c61257095d5b4567dc6b2acb582de61e6c654">
    <img src="https://img.shields.io/badge/VirusTotal-Cek%20Laporan-394EFF?style=for-the-badge&logo=virustotal&logoColor=white&labelColor=19110F" alt="Laporan VirusTotal" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/Lowwhere/Saku?style=for-the-badge&label=Lisensi&labelColor=19110F&color=F7A79D" alt="Lisensi MIT" />
  </a>
</p>

---

## Daftar Isi

- [Fitur](#fitur)
- [Tangkapan Layar](#tangkapan-layar)
- [Unduhan](#unduhan)
- [Cara Menggunakan](#cara-menggunakan)
- [Privasi dan Keamanan Data](#privasi-dan-keamanan-data)
- [Teknologi](#teknologi)
- [Build dari Sumber](#build-dari-sumber)
- [Lisensi](#lisensi)

## Fitur

- **Multi-dompet** — kelola dompet tunai, bank, dan e-wallet dengan saldo awal masing-masing. Saldo berjalan dihitung otomatis dari seluruh transaksi, termasuk transfer masuk dan keluar.
- **Catat transaksi cepat** — tiga jenis transaksi: pengeluaran, pemasukan, dan transfer antar dompet. Dilengkapi keypad nominal khusus (termasuk tombol `000`), pemilih kategori, dompet, tanggal, dan catatan.
- **Riwayat lengkap** — transaksi dikelompokkan per hari, bisa dicari, difilter berdasarkan jenis, dan ditelusuri per bulan dengan ringkasan pemasukan, pengeluaran, serta selisih.
- **Anggaran bulanan** — tetapkan batas pengeluaran untuk tiap kategori. Saku menampilkan progress bar, persentase, sisa atau kelebihan anggaran, dan menandai kategori yang sudah terpakai meski belum dianggarkan.
- **Laporan** — arus kas bulanan, donut chart pengeluaran per kategori, dan grafik batang tren 6 bulan.
- **Kelola kategori dan dompet** — tambah, ubah, atau hapus dengan pilihan ikon dan warna. Data yang masih dipakai transaksi dilindungi dari penghapusan.
- **Ekspor CSV** — simpan seluruh transaksi ke file CSV (UTF-8 dengan BOM) agar mudah dibuka di Excel atau Google Sheets.
- **Data contoh** — isi aplikasi dengan 3 dompet, transaksi 6 bulan, dan anggaran contoh untuk mencoba semua fitur dengan cepat.
- **Sembunyikan saldo** — samarkan nominal di kartu saldo beranda saat berada di tempat umum.
- **Tema gelap dan terang** — palet hangat terakota dan krem dengan permukaan datar, kartu membulat, serta tipografi SF Pro Display.
- **100% offline** — tidak ada akun, server, iklan, atau koneksi internet. Semua data tersimpan di perangkat.

## Tangkapan Layar

|                              Beranda                              |                            Catat Transaksi                            |                               Transaksi                               |
| :---------------------------------------------------------------: | :-------------------------------------------------------------------: | :-------------------------------------------------------------------: |
|   <img src="screenshots/home.png" alt="Beranda" width="250" />    | <img src="screenshots/catat.png" alt="Catat Transaksi" width="250" /> |  <img src="screenshots/transaksi.png" alt="Transaksi" width="250" />  |
|                           **Anggaran**                            |                              **Laporan**                              |                            **Pengaturan**                             |
| <img src="screenshots/anggaran.png" alt="Anggaran" width="250" /> |    <img src="screenshots/laporan.png" alt="Laporan" width="250" />    | <img src="screenshots/pengaturan.png" alt="Pengaturan" width="250" /> |

## Unduhan

- **Rilis terbaru:** [github.com/Lowwhere/Saku/releases/latest](https://github.com/Lowwhere/Saku/releases/latest)
- **APK v1.0.0 (debug):** [`dist/Saku-1.0.0-debug.apk`](dist/Saku-1.0.0-debug.apk) (±24,4 MB)
- **SHA-256:** `1379deede7b74b536f913e9f597c61257095d5b4567dc6b2acb582de61e6c654`
- **VirusTotal:** [Lihat laporan untuk APK di atas](https://www.virustotal.com/gui/file/1379deede7b74b536f913e9f597c61257095d5b4567dc6b2acb582de61e6c654)

Persyaratan perangkat:

- Android 8.0 (API 26) atau lebih baru
- Tidak memerlukan akses internet

## Cara Menggunakan

### 1. Instal aplikasi

1. Unduh APK dari halaman **Releases** atau tautan di bagian [Unduhan](#unduhan).
2. Buka file APK yang sudah diunduh.
3. Jika muncul peringatan, aktifkan izin **Instal aplikasi tak dikenal** untuk aplikasi file manager atau browser yang kamu gunakan.
4. Ketuk **Instal**, lalu buka aplikasi **Saku**.

### 2. Kenali layar utama

| Bagian | Fungsi |
| --- | --- |
| **Beranda** | Total saldo semua dompet, pemasukan dan pengeluaran bulan ini, tombol aksi cepat (Pemasukan, Pengeluaran, Transfer, Anggaran), ringkasan anggaran, dan transaksi terbaru. |
| **Transaksi** | Pencarian, filter jenis transaksi, ringkasan bulanan, dan daftar transaksi per hari. |
| **Catat** (tombol `+` di tengah bawah) | Membuka editor untuk mencatat pengeluaran, pemasukan, atau transfer baru. |
| **Anggaran** | Total anggaran bulan berjalan dan daftar anggaran per kategori. |
| **Laporan** | Arus kas, rincian pengeluaran per kategori, dan tren 6 bulan. |
| **Pengaturan** (ikon gerigi di kanan atas Beranda) | Sembunyikan saldo, kelola dompet dan kategori, ekspor CSV, muat data contoh, dan hapus semua data. |

### 3. Mencatat transaksi

1. Ketuk tombol **Catat** (ikon `+` di tengah bilah bawah), atau gunakan aksi cepat di Beranda.
2. Pilih jenis transaksi: **Pengeluaran**, **Pemasukan**, atau **Transfer**.
3. Masukkan nominal melalui keypad. Gunakan `000` untuk menambah tiga nol sekaligus dan ikon hapus untuk menghapus satu digit.
4. Untuk pengeluaran dan pemasukan, pilih **Kategori** dan **Dompet**. Untuk transfer, pilih **Dompet** asal dan **Dompet tujuan**.
5. Ketuk **Tanggal** jika transaksi bukan untuk hari ini, lalu pilih tanggal pada kalender.
6. Tambahkan **catatan** bila perlu, misalnya "Makan siang".
7. Ketuk **Simpan**. Untuk membatalkan, ketuk tombol **X** di kiri atas.

### 4. Mengubah atau menghapus transaksi

1. Buka tab **Transaksi**, lalu ketuk transaksi yang ingin diubah.
2. Ubah nominal, kategori, dompet, tanggal, atau catatan, kemudian ketuk **Simpan**.
3. Untuk menghapus, ketuk ikon **tempat sampah** di kanan atas, lalu konfirmasi **Hapus**.

### 5. Mengelola dompet dan kategori

1. Buka **Pengaturan → Dompet** atau **Pengaturan → Kategori**.
2. Ketuk **Tambah** untuk membuat dompet atau kategori baru. Pilih ikon dan warna yang diinginkan.
3. Ketuk salah satu item untuk mengubahnya.
4. Dompet atau kategori yang masih dipakai transaksi tidak dapat dihapus. Pindahkan atau hapus transaksinya terlebih dahulu. Saku selalu menyisakan minimal satu dompet dan satu kategori untuk tiap jenis transaksi.

### 6. Menyusun anggaran bulanan

1. Buka tab **Anggaran**.
2. Ketuk **Tambah**, pilih kategori pengeluaran, lalu masukkan batas anggaran bulanan.
3. Anggaran berlaku otomatis setiap bulan. Kartu anggaran menampilkan nominal terpakai, persentase, dan sisa atau kelebihan dana.
4. Ketuk kartu anggaran untuk mengubah atau menghapusnya.

### 7. Melihat laporan

1. Buka tab **Laporan**.
2. Gunakan tombol panah di samping nama bulan untuk berpindah bulan.
3. Lihat **arus kas** (pemasukan, pengeluaran, dan selisih), **rincian pengeluaran per kategori**, serta **tren 6 bulan**.

### 8. Mengatur dan mencadangkan data

- **Muat data contoh:** buka **Pengaturan → Muat data contoh** untuk mengisi 3 dompet, transaksi 6 bulan, dan anggaran contoh. Cocok untuk mencoba semua fitur.
- **Ekspor CSV:** buka **Pengaturan → Ekspor transaksi**, lalu pilih lokasi penyimpanan file. Kolom yang dihasilkan: `Tanggal, Jenis, Kategori, Dompet, Dompet Tujuan, Jumlah, Catatan`.
- **Hapus semua data:** buka **Pengaturan → Hapus semua data** untuk mengembalikan Saku ke kondisi awal.
- **Sembunyikan saldo:** aktifkan di **Pengaturan** untuk menyamarkan nominal pada kartu saldo Beranda.
- Data hanya tersimpan di perangkat. Menghapus aplikasi akan menghapus seluruh data, jadi ekspor CSV terlebih dahulu bila ingin menyimpannya.

## Privasi dan Keamanan Data

- Saku tidak meminta izin internet maupun izin penyimpanan khusus.
- Tidak ada akun, pelacakan, iklan, atau pengiriman data ke server mana pun.
- Seluruh data disimpan lokal di perangkat menggunakan Room (SQLite) dengan nama database `saku.db`.
- Ekspor CSV memakai Storage Access Framework Android, sehingga kamu memilih sendiri lokasi file tanpa memberi izin penyimpanan penuh.

## Teknologi

| Lapisan | Pilihan |
| --- | --- |
| Bahasa | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 (BOM 2024.12.01), SF Pro Display |
| Navigasi | Navigation Compose 2.8.5 |
| Database | Room 2.6.1 (KSP) |
| Arsitektur | MVVM — `SakuViewModel` + `StateFlow`, repository, DAO/Flow |
| Grafis | Canvas Compose untuk donut chart dan grafik batang |
| Build | AGP 8.7.3, Gradle 8.9, JDK 17+, compileSdk/targetSdk 35, minSdk 26 |
| Pengujian | JUnit 4 untuk logika keuangan dan formatter |

## Build dari Sumber

Prasyarat:

- JDK 17 atau lebih baru (proyek diuji dengan JDK 21, target bytecode 17)
- Android SDK dengan platform **Android 15 (API 35)**, Build-Tools **35.0.0**, dan Platform-Tools
- `ANDROID_HOME` mengarah ke SDK, atau sesuaikan `local.properties` (`sdk.dir=...`)

```bash
git clone https://github.com/Lowwhere/Saku.git
cd Saku

# Build APK debug
./gradlew assembleDebug

# Jalankan unit test
./gradlew testDebugUnitTest

# Build dan test sekaligus
./gradlew assembleDebug testDebugUnitTest
```

APK debug dihasilkan di `app/build/outputs/apk/debug/app-debug.apk`. Pasang ke perangkat atau emulator dengan:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Struktur proyek:

```text
Saku/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/saku/app/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/            # Model, DAO, database, repository, data contoh
│       │   │   ├── ui/
│       │   │   │   ├── SakuViewModel.kt
│       │   │   │   ├── navigation/  # SakuApp, rute, bottom bar
│       │   │   │   ├── components/  # SakuCard, TransactionRow, MonthSwitcher, dll.
│       │   │   │   ├── screens/     # Beranda, Transaksi, Catat, Anggaran, Laporan, Pengaturan, Dompet, Kategori
│       │   │   │   └── theme/       # Warna, tipografi, tema
│       │   │   └── util/            # Formatter, logika keuangan
│       │   └── res/                 # Font, ikon adaptif, tema, aturan backup
│       └── test/                    # Unit test logika keuangan dan formatter
├── dist/                            # APK siap pasang
├── docs/                            # Logo untuk README
├── screenshots/                     # Tangkapan layar untuk README
├── LICENSE
└── README.md
```

## CI dan Rilis Otomatis

Dua workflow GitHub Actions tersedia di `.github/workflows/`:

- **CI** (`ci.yml`) — build APK debug dan menjalankan unit test pada setiap push atau pull request ke `main`, lalu mengunggah APK sebagai artifact.
- **Release** (`release.yml`) — berjalan saat tag `v*` di-push: build, test, menyalin APK ke `dist/Saku-<versi>-debug.apk`, mengunggah `SHA256SUMS.txt`, lalu membuat GitHub Release. Jika secret `VIRUSTOTAL_API_KEY` diatur di **Settings → Secrets and variables → Actions**, APK juga otomatis diunggah ke VirusTotal.

Tag harus sama dengan `v` diikuti `versionName` pada `app/build.gradle.kts` (saat ini `v1.0.0`). Contoh membuat rilis:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Lisensi

Proyek ini dilisensikan di bawah **MIT License**. Lihat file [LICENSE](LICENSE) untuk detailnya.
