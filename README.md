# ✅ DO.IT — Daily Task Activity

Aplikasi desktop manajemen tugas harian berbasis "Java Swing" dengan tampilan bergaya dashboard web modern dan penyimpanan data di "PostgreSQL". 
Proyek ini dibuat sebagai tugas kelompok mata kuliah "Pemrograman Berorientasi Objek (PBO)" untuk menerapkan konsep OOP: abstraction, inheritance, polymorphism, dan encapsulation.

## Daftar Isi
- [Fitur](#fitur)
- [Konsep OOP yang Diterapkan](#konsep-oop-yang-diterapkan)
- [Aturan Prioritas](#aturan-prioritas)
- [Teknologi](#teknologi)
- [Struktur Proyek](#struktur-proyek)
- [Setup Database](#setup-database)
- [Menjalankan Aplikasi](#menjalankan-aplikasi)
- [Cara Penggunaan](#cara-penggunaan)
- [Anggota Kelompok](#anggota-kelompok)

## Fitur

DASHBOARD
- Kartu ringkasan: tugas "Selesai", "Belum Selesai", "Mendesak", dan "Progres penyelesaian" (persentase dan progress bar)
- Grafik distribusi tugas aktif per kategori
- Ringkasan jumlah tugas aktif berdasarkan prioritas (Mendesak, Tinggi, Sedang)
- Daftar tugas aktif terdekat dan terlambat, lengkap dengan tombol selesai

DAFTAR TUGAS
- Tambah tugas baru (judul, kategori, batas waktu, detail) dengan validasi input
- Deadline opsional: kosongkan kolom batas waktu untuk tugas tanpa deadline
- Tombol tanggal cepat: Hari Ini, Besok, +3 Hari, +7 Hari
- Urutkan berdasarkan urutan input, deadline terdekat, atau prioritas tertinggi
- Filter berdasarkan kategori: Semua, Akademik, Harian, Proyek
- Penanda sisa waktu otomatis ("Hari ini!", "Besok", "... hari lagi", "Terlambat ... hari")
- Tugas yang sudah selesai otomatis dipindah ke bagian akhir daftar
- Klik 2x pada baris untuk menandai selesai (dengan konfirmasi), tekan `Delete` untuk menghapus

KALENDER TUGAS
- Tampilan kalender bulanan dengan penanda tugas pada tiap tanggal
- Navigasi Bulan Lalu, Hari Ini, dan Bulan Depan
- Panel agenda per tanggal dan tombol tambah tugas pada tanggal terpilih

PENYIMPANAN DATA
- Data tersimpan di PostgreSQL (tambah, tandai selesai, dan hapus langsung tersinkron ke database)
- Database dan tabel dibuat otomatis saat aplikasi pertama dijalankan
- Jika database tidak terhubung, aplikasi tetap berjalan dengan penyimpanan sementara di memori (disertai peringatan)

## Konsep OOP yang Diterapkan

- Abstraction : `Task` adalah abstract class dengan method abstrak `getPrioritasDasar()`, `getBatasMendesakHari()`, `getJenis()`, dan `getDetail()` 
- Inheritance : `AcademicTask`, `DailyTask`, dan `ProjectTask` mewarisi `Task` 
- Polymorphism : Tiap subclass punya prioritas dasar dan ambang "Mendesak" sendiri. `getPriority()` di `Task` memanggilnya secara polimorfik 
- Encapsulation : Atribut dibuat `private` dan diakses lewat getter/setter 
- Factory Pattern : `TaskFactory.buat()` membuat objek `Task` sesuai jenisnya, dipakai oleh `TaskManager` dan `TaskDAO` 
- DAO Pattern : `TaskDAO` memisahkan akses database (INSERT, SELECT, UPDATE, DELETE) dari logika aplikasi 


## Aturan Prioritas

| Jenis                     | Detail yang disimpan | Prioritas dasar | Menjadi **Mendesak** jika sisa waktu |
|---------------------------|----------------------|-----------------|--------------------------------------|
| `ProjectTask` (Proyek)    | Nama proyek          | Tinggi          | ≤ 3 hari                             |
| `AcademicTask` (Akademik) | Mata kuliah          | Tinggi          | ≤ 2 hari                             |
| `DailyTask` (Harian)      | Catatan              | Sedang          | ≤ 1 hari                             |

- Tugas yang "sudah lewat deadline" tetap dihitung Mendesak selama belum selesai.
- Tugas yang "sudah selesai" atau "tanpa deadline" tidak pernah dianggap Mendesak.
- Statistik dashboard (grafik kategori dan ringkasan prioritas) hanya menghitung tugas yang belum selesai, sehingga angkanya selalu sama dengan kartu "Belum Selesai".

## Teknologi
- Java 21
- Java Swing 
- PostgreSQL + JDBC + NEON DB (`org.postgresql:postgresql:42.7.4`)
- Maven

## Struktur Proyek
```
Project_PBO_GUI-Kelompok/
├── pom.xml
├── db/
│   ├── db_todo.sql              # Skrip pembuatan database dan tabel (opsional, bisa otomatis)
│   └── data_contoh.sql          # Data contoh untuk demo (opsional)
└── src/main/java/
    ├── model/
    │   ├── Task.java            # Abstract class + template method getPriority()
    │   ├── AcademicTask.java
    │   ├── DailyTask.java
    │   ├── ProjectTask.java
    │   └── TaskFactory.java     # Factory pembuat objek Task
    ├── database/
    │   ├── KoneksiDB.java       # Koneksi PostgreSQL + pembuatan database/tabel otomatis
    │   └── TaskDAO.java         # Operasi CRUD ke tabel tasks
    ├── service/
    │   └── TaskManager.java     # Logika tambah, hapus, tandai selesai, filter
    └── view/
        ├── MainFrame.java       # Tampilan utama (GUI) dan method main
        └── TaskTableModel.java  # Model data untuk tabel
```

## Setup Database

Prasyarat: JDK 21+, Maven, dan PostgreSQL yang sudah berjalan di `localhost:5432`.

1. Buka `src/main/java/database/KoneksiDB.java`, lalu sesuaikan `USER` dan `PASS` dengan PostgreSQL di laptop pengguna.
   ```java
   private static final String USER = "postgres";
   private static final String PASS = "password_postgres_kamu";
   ```
2. Tidak perlu membuat database manual. Saat pertama dijalankan, aplikasi membuat database `db_todo` dan tabel `tasks` otomatis.
3. (Opsional) Kalau mau membuatnya manual atau mengisi data contoh, jalankan file di folder `db/` lewat `psql` atau pgAdmin:
   ```bash
   psql -U postgres -f db/db_todo.sql
   psql -U postgres -d db_todo -f db/data_contoh.sql
   ```

**Struktur tabel `tasks`:**

| Kolom       | Tipe        | Keterangan                     |
|-------------|-------------|--------------------------------|
| `id`        | SERIAL (PK) | Dibuat otomatis                |
| `judul`     | VARCHAR(200)| Wajib diisi                    |
| `deadline`  | DATE        | Boleh kosong (tanpa deadline)  |
| `selesai`   | BOOLEAN     | Default `FALSE`                |
| `jenis`     | VARCHAR(20) | Akademik / Harian / Proyek     |
| `detail`    | VARCHAR(200)| Mata kuliah/catatan/nama proyek|

## Menjalankan Aplikasi

1. Clone repository
   ```bash
   git clone https://github.com/Syaukaaaa/Project_PBO_GUI-Kelompok.git
   cd Project_PBO_GUI-Kelompok
   ```

2. Jalankan lewat IDE (paling mudah)
   - Buka folder proyek di VS Code, IntelliJ IDEA, atau NetBeans sebagai proyek **Maven** supaya driver PostgreSQL ikut terunduh
   - Jalankan class `view.MainFrame`

3. Atau lewat terminal dengan Maven
   ```bash
   mvn compile exec:java
   ```

## Cara Penggunaan
1. Buka halaman **Daftar Tugas** dari sidebar, atau klik **+ Buat Tugas** di pojok kanan atas.
2. Isi judul, pilih kategori, isi batas waktu dengan format `DD-MM-YYYY` (contoh: `05-12-2026`) atau kosongkan jika tanpa deadline, lalu isi detail.
3. Klik **+ Tambah Tugas** atau tekan `Enter`.
4. Pantau progres dan tugas mendesak di **Dashboard**, dan lihat jadwal di **Kalender Tugas**.
5. Klik 2x baris tugas (atau tombol **Tandai Selesai**) untuk menyelesaikan tugas.

## Anggota Kelompok

1. Helmi Mohammad Fajari/254107060023
2. Maulidya Zahra Naysilla Marsha/254107060078
3. Meliza Haizi Kadar/254107060160
4. M. Abhirama Putra/254107060032
5. Syauka Daffa Aryasatya/254107060029 
