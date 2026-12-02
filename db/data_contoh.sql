-- Data contoh (opsional) untuk demo, jalankan di database db_todo
INSERT INTO tasks (judul, deadline, selesai, jenis, detail) VALUES
('Project Akhir GUI OOP',           CURRENT_DATE + 2, FALSE, 'Proyek',   'DO.IT Web Dashboard'),
('Presentasi Demo PBO',             CURRENT_DATE + 5, FALSE, 'Proyek',   'Aplikasi Manajemen Tugas'),
('Laporan Praktikum Basis Data',    CURRENT_DATE + 6, FALSE, 'Akademik', 'Sistem Basis Data'),
('Quiz Algoritma & Struktur Data',  CURRENT_DATE + 1, FALSE, 'Akademik', 'Struktur Data'),
('Belanja Kebutuhan Kos',           CURRENT_DATE,     FALSE, 'Harian',   'Kopi, kertas A4 & alat tulis'),
('Revisi Bab 1 Proposal',           CURRENT_DATE - 1, FALSE, 'Akademik', 'Metodologi Penelitian'),
('Tugas tanpa deadline',            NULL,             FALSE, 'Harian',   'Contoh tanpa deadline');
