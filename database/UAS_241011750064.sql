CREATE DATABASE IF NOT EXISTS UAS_241011750064 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE UAS_241011750064;
CREATE TABLE tb_login (
 username VARCHAR(50) PRIMARY KEY,
 password VARCHAR(255) NOT NULL
);
CREATE TABLE tb_kendaraan (
 kode_kendaraan VARCHAR(15) PRIMARY KEY,
 nama_kendaraan VARCHAR(100) NOT NULL,
 nomor_polisi VARCHAR(20) NOT NULL UNIQUE,
 jenis_kendaraan VARCHAR(20) NOT NULL,
 tanggal_masuk DATE NOT NULL,
 transmisi VARCHAR(20) NOT NULL,
 status VARCHAR(20) NOT NULL,
 keterangan TEXT
);
INSERT INTO tb_login VALUES ('admin',SHA2('admin123',256));
INSERT INTO tb_kendaraan VALUES
('K001','Toyota Avanza','B 1425 WZA','Mobil','2025-02-01','Manual','Tersedia','7 kursi'),
('K002','Honda Brio','B 2258 NAL','Mobil','2025-03-11','Matic','Disewa','Putih'),
('K003','Yamaha NMAX','B 3961 VRT','Motor','2025-05-21','Matic','Perawatan','Servis berkala'),
('K004','Honda Vario 160','B 4127 KSA','Motor','2025-08-12','Matic','Tersedia','Dua helm'),
('K005','Suzuki Ertiga','B 1846 FLA','Mobil','2026-01-09','Manual','Tersedia','Abu-abu');
