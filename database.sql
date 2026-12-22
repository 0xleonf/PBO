CREATE DATABASE IF NOT EXISTS db_keuangan
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_keuangan;

CREATE TABLE IF NOT EXISTS transaksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATE NOT NULL,
    jenis ENUM('Pemasukan', 'Pengeluaran') NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    keterangan VARCHAR(255) DEFAULT '',
    nominal DECIMAL(15, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Contoh data awal (opsional)
INSERT INTO transaksi (tanggal, jenis, kategori, keterangan, nominal) VALUES
('2026-12-01', 'Pemasukan', 'Gaji', 'Gaji bulanan', 5000000.00),
('2026-12-02', 'Pengeluaran', 'Makanan & Minuman', 'Makan siang dan kopi', 75000.00),
('2026-12-03', 'Pengeluaran', 'Transportasi', 'Isi bensin motor', 50000.00);
