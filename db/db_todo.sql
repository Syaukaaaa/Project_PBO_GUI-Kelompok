-- Jalankan di psql / pgAdmin. Catatan: aplikasi juga membuat database dan tabel ini otomatis saat pertama dijalankan.
CREATE DATABASE db_todo;

-- Pindah ke database db_todo (di psql: \c db_todo), lalu jalankan:
CREATE TABLE IF NOT EXISTS tasks (
    id SERIAL PRIMARY KEY,
    judul VARCHAR(200) NOT NULL,
    deadline DATE NULL,
    selesai BOOLEAN NOT NULL DEFAULT FALSE,
    jenis VARCHAR(20) NOT NULL,   -- Akademik / Harian / Proyek
    detail VARCHAR(200)
);
