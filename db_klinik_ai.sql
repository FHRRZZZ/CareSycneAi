-- SQL Schema for Aplikasi Klinik Java + AI (db_klinik_ai)
CREATE DATABASE IF NOT EXISTS db_klinik_ai;
USE db_klinik_ai;

-- 1. Tabel SPESIALISASI
CREATE TABLE IF NOT EXISTS spesialisasi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL UNIQUE,
    deskripsi TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Tabel PASIEN
CREATE TABLE IF NOT EXISTS pasien (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    tanggal_lahir DATE NOT NULL,
    jenis_kelamin ENUM('L', 'P') NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    alamat TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Tabel DOKTER
CREATE TABLE IF NOT EXISTS dokter (
    id INT AUTO_INCREMENT PRIMARY KEY,
    spesialisasi_id INT NULL,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    jadwal VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (spesialisasi_id) REFERENCES spesialisasi(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Tabel JANJI_TEMU
CREATE TABLE IF NOT EXISTS janji_temu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pasien_id INT NOT NULL,
    dokter_id INT NOT NULL,
    tanggal DATETIME NOT NULL,
    keluhan TEXT NOT NULL,
    status ENUM('Menunggu', 'Selesai', 'Batal') DEFAULT 'Menunggu',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pasien_id) REFERENCES pasien(id) ON DELETE CASCADE,
    FOREIGN KEY (dokter_id) REFERENCES dokter(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Tabel REKAM_MEDIS
CREATE TABLE IF NOT EXISTS rekam_medis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    janji_id INT UNIQUE NULL,
    pasien_id INT NOT NULL,
    diagnosis VARCHAR(255) NOT NULL,
    catatan TEXT NULL,
    tanggal DATETIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (janji_id) REFERENCES janji_temu(id) ON DELETE SET NULL,
    FOREIGN KEY (pasien_id) REFERENCES pasien(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Tabel RESEP_OBAT
CREATE TABLE IF NOT EXISTS resep_obat (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rekam_id INT NOT NULL,
    nama_obat VARCHAR(150) NOT NULL,
    dosis VARCHAR(100) NOT NULL,
    aturan_pakai VARCHAR(150) NOT NULL,
    FOREIGN KEY (rekam_id) REFERENCES rekam_medis(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- INSERT SEED DATA
-- 1. Spesialisasi
INSERT INTO spesialisasi (nama, deskripsi) VALUES
('Umum', 'Dokter umum yang menangani keluhan kesehatan mendasar dan pemeriksaan rutin.'),
('Anak / Pediatri', 'Spesialis kesehatan bayi, anak-anak, dan remaja.'),
('Gigi & Mulut', 'Spesialis kesehatan gigi, gusi, dan perawatan mulut.'),
('Kandungan / Obgyn', 'Spesialis kehamilan, persalinan, dan reproduksi wanita.'),
('Penyakit Dalam', 'Spesialis diagnosis dan pengobatan non-bedah untuk organ dalam orang dewasa.'),
('Saraf / Neurologi', 'Spesialis gangguan otak, saraf tulang belakang, dan saraf tepi.');

-- 2. Dokter
INSERT INTO dokter (spesialisasi_id, nama, no_hp, jadwal) VALUES
(1, 'Dr. Budi Santoso', '081234567890', 'Senin - Jumat (08:00 - 12:00)'),
(1, 'Dr. Siti Aminah', '081234567891', 'Senin - Jumat (13:00 - 17:00)'),
(2, 'Dr. Andi Wijaya, Sp.A', '081234567892', 'Selasa & Kamis (10:00 - 14:00)'),
(3, 'Drg. Citra Lestari', '081234567893', 'Senin, Rabu, Jumat (09:00 - 13:00)'),
(4, 'Dr. Diana Putri, Sp.OG', '081234567894', 'Senin - Kamis (14:00 - 18:00)'),
(5, 'Dr. Eko Prasetyo, Sp.PD', '081234567895', 'Rabu & Jumat (15:00 - 19:00)'),
(6, 'Dr. Farhan Nulhakim, Sp.S', '081234567896', 'Selasa & Jumat (13:00 - 16:00)');

-- 3. Pasien
INSERT INTO pasien (nama, tanggal_lahir, jenis_kelamin, no_hp, alamat) VALUES
('Rian Hidayat', '1995-08-12', 'L', '085711122233', 'Jl. Merdeka No. 45, Jakarta'),
('Siti Rahma', '1998-03-24', 'P', '085744455566', 'Jl. Kenanga No. 12, Bandung'),
('Aditya Nugraha', '2015-05-10', 'L', '085777788899', 'Jl. Mawar No. 3, Surabaya'),
('Lani Wijaya', '1988-11-30', 'P', '081399998888', 'Jl. Melati No. 8, Yogyakarta');

-- 4. Janji Temu
INSERT INTO janji_temu (pasien_id, dokter_id, tanggal, keluhan, status) VALUES
(1, 1, '2026-05-18 09:30:00', 'Demam tinggi sejak 2 hari yang lalu disertai flu dan sakit tenggorokan.', 'Menunggu'),
(2, 4, '2026-05-18 14:30:00', 'Kontrol kehamilan trimester kedua rutin, sering merasa mual di pagi hari.', 'Menunggu'),
(3, 3, '2026-05-17 10:00:00', 'Gigi graham kanan bawah berlubang dan terasa nyeri jika makan/minum dingin.', 'Selesai'),
(4, 5, '2026-05-17 16:00:00', 'Sering merasa nyeri di bagian ulu hati setelah makan, perut terasa kembung dan mual.', 'Selesai');

-- 5. Rekam Medis
INSERT INTO rekam_medis (janji_id, pasien_id, diagnosis, catatan, tanggal) VALUES
(3, 3, 'Pulpitis Reversibel pada gigi 46', 'Dilakukan penambalan sementara pada gigi graham 46. Pasien diminta kembali 1 minggu lagi untuk penambalan permanen jika tidak ada keluhan nyeri lagi.', '2026-05-17 10:30:00'),
(4, 4, 'Dispepsia (GERD ringan)', 'Pasien disarankan makan dalam porsi kecil namun sering, hindari makanan pedas, asam, bersoda, dan jangan langsung tidur setelah makan (minimal jeda 2 jam).', '2026-05-17 16:30:00');

-- 6. Resep Obat
INSERT INTO resep_obat (rekam_id, nama_obat, dosis, aturan_pakai) VALUES
(1, 'Cataflam 50mg', '10 tablet', '3x1 tablet setelah makan (bila nyeri)'),
(1, 'Paracetamol 500mg', '10 tablet', '3x1 tablet setelah makan (bila demam/nyeri)'),
(2, 'Omeprazole 20mg', '14 kapsul', '2x1 kapsul sebelum makan (30 menit sebelum sarapan & makan malam)'),
(2, 'Antasida Doen', '1 botol sirup', '3x1 sendok takar sebelum makan (dikunyah/diminum)');
