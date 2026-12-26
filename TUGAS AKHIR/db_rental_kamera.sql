CREATE DATABASE IF NOT EXISTS db_rental_kamera;
USE db_rental_kamera;

-- 1. Tabel Alat Sewa (Kamera, Lensa, Aksesoris)
CREATE TABLE IF NOT EXISTS alat_sewa (
    kode_alat VARCHAR(20) PRIMARY KEY,
    jenis_alat VARCHAR(20) NOT NULL,
    nama_alat VARCHAR(100) NOT NULL,
    harga_sewa_per_hari DOUBLE NOT NULL,
    status_tersedia BOOLEAN DEFAULT TRUE,
    spec_1 VARCHAR(50),
    spec_2 VARCHAR(50)
);

-- 2. Tabel Pelanggan
CREATE TABLE IF NOT EXISTS pelanggan (
    id_pelanggan VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    no_ktp VARCHAR(20) NOT NULL,
    no_telepon VARCHAR(20) NOT NULL
);

-- 3. Tabel Transaksi Sewa
CREATE TABLE IF NOT EXISTS transaksi_sewa (
    id_transaksi VARCHAR(20) PRIMARY KEY,
    id_pelanggan VARCHAR(20) NOT NULL,
    tanggal_pinjam DATE NOT NULL,
    tanggal_kembali_rencana DATE NOT NULL,
    durasi_hari INT NOT NULL,
    pakai_asuransi BOOLEAN NOT NULL,
    total_biaya DOUBLE NOT NULL,
    denda DOUBLE DEFAULT 0,
    status_selesai BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 4. Tabel Detail Transaksi
CREATE TABLE IF NOT EXISTS detail_transaksi (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi VARCHAR(20) NOT NULL,
    kode_alat VARCHAR(20) NOT NULL,
    subtotal DOUBLE NOT NULL,
    FOREIGN KEY (id_transaksi) REFERENCES transaksi_sewa(id_transaksi)
        ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (kode_alat) REFERENCES alat_sewa(kode_alat)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- Data Awal (Aman dijalankan ulang karena menggunakan INSERT IGNORE)
INSERT IGNORE INTO alat_sewa (kode_alat, jenis_alat, nama_alat, harga_sewa_per_hari, status_tersedia, spec_1, spec_2) VALUES
('KMR-01', 'Kamera', 'Sony a6400 Kit 16-50mm', 150000, TRUE, '24', 'APS-C'),
('KMR-02', 'Kamera', 'Sony A7 III Body', 250000, TRUE, '24', 'Full Frame'),
('KMR-03', 'Kamera', 'Fujifilm X-T4', 180000, TRUE, '26', 'APS-C'),
('LNS-01', 'Lensa', 'Sony FE 50mm f/1.8', 85000, TRUE, '50mm', 'f/1.8'),
('LNS-02', 'Lensa', 'Sigma 24-70mm f/2.8', 150000, TRUE, '24-70mm', 'f/2.8'),
('AKS-01', 'Aksesoris', 'Flash Godox TT520 II', 45000, TRUE, 'Lighting', '310'),
('AKS-02', 'Aksesoris', 'Tripod Manfrotto Befree', 50000, TRUE, 'Tripod', '1500'),
('AKS-03', 'Aksesoris', 'DJI Ronin-SC Gimbal', 120000, TRUE, 'Stabilizer', '1100');
