-- ====================================================
-- SISTEM INFORMASI MANAJEMEN KLINIK & ASISTEN AI
-- Kelompok 3
-- Nama Anggota:
-- 1. Miqdad Fairruz Haq 
-- 2. Mochammad Ijlal Annadhif
-- 3. Muhammad Susilo
-- 4. Roy Berkat Zahluku
-- ====================================================

CREATE DATABASE IF NOT EXISTS db_klinik;
USE db_klinik;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS resep_obat;
DROP TABLE IF EXISTS rekam_medis;
DROP TABLE IF EXISTS janji_temu;
DROP TABLE IF EXISTS dokter;
DROP TABLE IF EXISTS pasien;
SET FOREIGN_KEY_CHECKS = 1;

-- ====================================================
-- 1. Tabel PASIEN
-- ====================================================
CREATE TABLE IF NOT EXISTS pasien (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    tanggal_lahir DATE NOT NULL,
    jenis_kelamin ENUM('L','P') NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    alamat TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====================================================
-- 2. Tabel DOKTER
-- ====================================================
CREATE TABLE IF NOT EXISTS dokter (
    id INT AUTO_INCREMENT PRIMARY KEY,
    spesialisasi VARCHAR(100) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    jadwal VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====================================================
-- 3. Tabel JANJI TEMU
-- ====================================================
CREATE TABLE IF NOT EXISTS janji_temu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pasien_id INT NOT NULL,
    dokter_id INT NOT NULL,
    tanggal DATETIME NOT NULL,
    keluhan TEXT NOT NULL,
    status ENUM('Menunggu','Selesai','Batal') DEFAULT 'Menunggu',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pasien_id) REFERENCES pasien(id) ON DELETE CASCADE,
    FOREIGN KEY (dokter_id) REFERENCES dokter(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====================================================
-- 4. Tabel REKAM MEDIS
-- ====================================================
CREATE TABLE IF NOT EXISTS rekam_medis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    janji_id INT UNIQUE,
    pasien_id INT NOT NULL,
    diagnosis VARCHAR(255) NOT NULL,
    catatan TEXT,
    tanggal DATETIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (janji_id) REFERENCES janji_temu(id) ON DELETE SET NULL,
    FOREIGN KEY (pasien_id) REFERENCES pasien(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====================================================
-- 5. Tabel RESEP OBAT
-- ====================================================
CREATE TABLE IF NOT EXISTS resep_obat (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rekam_id INT NOT NULL,
    nama_obat VARCHAR(150) NOT NULL,
    dosis VARCHAR(100) NOT NULL,
    aturan_pakai VARCHAR(150) NOT NULL,
    FOREIGN KEY (rekam_id) REFERENCES rekam_medis(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====================================================
-- DUMMY DATA UNTUK TESTING APLIKASI
-- ====================================================
INSERT INTO pasien (nama, tanggal_lahir, jenis_kelamin, no_hp, alamat) VALUES
('Rian Hidayat', '1995-08-12', 'L', '085711122233', 'Jl. Merdeka No. 45, Jakarta'),
('Siti Rahma', '1998-03-24', 'P', '085744455566', 'Jl. Kenanga No. 12, Bandung');

INSERT INTO dokter (spesialisasi, nama, no_hp, jadwal) VALUES
('Umum', 'Dr. Budi Santoso', '081234567890', 'Senin - Jumat (08:00 - 12:00)'),
('Gigi & Mulut', 'Drg. Citra Lestari', '081234567893', 'Senin, Rabu, Jumat (09:00 - 13:00)');

INSERT INTO janji_temu (pasien_id, dokter_id, tanggal, keluhan, status) VALUES
(1, 1, '2026-05-18 09:30:00', 'Demam tinggi sejak 2 hari yang lalu', 'Selesai'),
(2, 2, '2026-05-19 14:30:00', 'Gigi berlubang dan ngilu', 'Menunggu');

INSERT INTO rekam_medis (janji_id, pasien_id, diagnosis, catatan, tanggal) VALUES
(1, 1, 'Tifus', 'Pasien dianjurkan istirahat total dan makan makanan lunak', '2026-05-18 10:00:00');

INSERT INTO resep_obat (rekam_id, nama_obat, dosis, aturan_pakai) VALUES
(1, 'Paracetamol', '500mg', '3x sehari sesudah makan');
