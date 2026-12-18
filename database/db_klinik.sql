-- ============================================================
-- Database: db_klinik
-- Tema    : Sistem Informasi Manajemen Klinik (Java + MySQL)
-- ============================================================

CREATE DATABASE IF NOT EXISTS db_klinik
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_klinik;

-- ------------------------------------------------------------
-- 1. Tabel Pasien
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pasien (
    id_pasien     INT AUTO_INCREMENT PRIMARY KEY,
    no_rm         VARCHAR(20) NOT NULL UNIQUE,
    nama          VARCHAR(100) NOT NULL,
    jenis_kelamin ENUM('Laki-laki', 'Perempuan') NOT NULL,
    tanggal_lahir DATE NOT NULL,
    no_telepon    VARCHAR(20),
    alamat        TEXT,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- 2. Tabel Dokter
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS dokter (
    id_dokter      INT AUTO_INCREMENT PRIMARY KEY,
    kode_dokter    VARCHAR(20) NOT NULL UNIQUE,
    nama           VARCHAR(100) NOT NULL,
    spesialis      VARCHAR(80) NOT NULL,
    no_telepon     VARCHAR(20),
    jadwal_praktik VARCHAR(100),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- 3. Tabel Kunjungan / Rekam Medis
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS kunjungan (
    id_kunjungan      INT AUTO_INCREMENT PRIMARY KEY,
    id_pasien         INT NOT NULL,
    id_dokter         INT NOT NULL,
    tanggal_kunjungan DATE NOT NULL,
    keluhan           TEXT NOT NULL,
    diagnosa          TEXT,
    tindakan_obat     TEXT,
    biaya             DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_kunjungan_pasien
        FOREIGN KEY (id_pasien) REFERENCES pasien(id_pasien)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_kunjungan_dokter
        FOREIGN KEY (id_dokter) REFERENCES dokter(id_dokter)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- ------------------------------------------------------------
-- Data Awal (Seed Data)
-- ------------------------------------------------------------
INSERT IGNORE INTO pasien (no_rm, nama, jenis_kelamin, tanggal_lahir, no_telepon, alamat) VALUES
('RM-001', 'Budi Santoso',    'Laki-laki', '1992-05-14', '081234567801', 'Jl. Merdeka No. 12, Jakarta'),
('RM-002', 'Siti Aminah',     'Perempuan', '1998-09-23', '081234567802', 'Jl. Melati No. 45, Bandung'),
('RM-003', 'Andi Pratama',    'Laki-laki', '1987-11-02', '081234567803', 'Jl. Sudirman No. 88, Surabaya'),
('RM-004', 'Dewi Lestari',    'Perempuan', '2001-03-19', '081234567804', 'Jl. Anggrek No. 7, Yogyakarta');

INSERT IGNORE INTO dokter (kode_dokter, nama, spesialis, no_telepon, jadwal_praktik) VALUES
('DR-001', 'dr. Hendra Wijaya',        'Dokter Umum',     '081398765401', 'Senin - Jumat, 08:00 - 14:00'),
('DR-002', 'drg. Rina Kusuma',         'Dokter Gigi',     '081398765402', 'Senin - Sabtu, 09:00 - 16:00'),
('DR-003', 'dr. Agus Setiawan, Sp.A',  'Spesialis Anak',  '081398765403', 'Selasa - Sabtu, 10:00 - 17:00'),
('DR-004', 'dr. Maya Sari, Sp.PD',     'Penyakit Dalam',  '081398765404', 'Senin - Kamis, 13:00 - 19:00');

INSERT INTO kunjungan (id_pasien, id_dokter, tanggal_kunjungan, keluhan, diagnosa, tindakan_obat, biaya)
SELECT p.id_pasien, d.id_dokter, '2026-12-10', 'Demam tinggi dan batuk 3 hari', 'ISPA Ringan', 'Paracetamol 500mg, OBH Sirup', 125000.00
FROM pasien p, dokter d
WHERE p.no_rm = 'RM-001' AND d.kode_dokter = 'DR-001'
  AND NOT EXISTS (SELECT 1 FROM kunjungan WHERE id_pasien = p.id_pasien AND tanggal_kunjungan = '2026-12-10');

INSERT INTO kunjungan (id_pasien, id_dokter, tanggal_kunjungan, keluhan, diagnosa, tindakan_obat, biaya)
SELECT p.id_pasien, d.id_dokter, '2026-12-12', 'Sakit gigi geraham kanan bawah', 'Karies Dentis', 'Penambalan Gigi + Asam Mefenamat', 250000.00
FROM pasien p, dokter d
WHERE p.no_rm = 'RM-002' AND d.kode_dokter = 'DR-002'
  AND NOT EXISTS (SELECT 1 FROM kunjungan WHERE id_pasien = p.id_pasien AND tanggal_kunjungan = '2026-12-12');

INSERT INTO kunjungan (id_pasien, id_dokter, tanggal_kunjungan, keluhan, diagnosa, tindakan_obat, biaya)
SELECT p.id_pasien, d.id_dokter, '2026-12-15', 'Nyeri ulu hati dan mual', 'Gastritis Akut', 'Omeprazole 20mg, Antasida Doen', 180000.00
FROM pasien p, dokter d
WHERE p.no_rm = 'RM-003' AND d.kode_dokter = 'DR-004'
  AND NOT EXISTS (SELECT 1 FROM kunjungan WHERE id_pasien = p.id_pasien AND tanggal_kunjungan = '2026-12-15');
