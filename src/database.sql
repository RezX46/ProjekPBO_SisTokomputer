-- Database SisTokomputer (jalankan di phpMyAdmin / MySQL)
CREATE DATABASE IF NOT EXISTS db_sistokomputer CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_sistokomputer;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) COLLATE utf8mb4_bin NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN','CUSTOMER') NOT NULL,
    balance DECIMAL(15,2) NOT NULL DEFAULT 0
) ENGINE=InnoDB;

-- Satu tabel untuk semua produk, kolom part_type & tdp_watt khusus PC_PART
CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category ENUM('LAPTOP','PREBUILT','PERIPHERAL','PC_PART') NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    item_condition ENUM('BARU','BEKAS') NOT NULL DEFAULT 'BARU',
    selling_price DECIMAL(15,2) NOT NULL,
    cost_price DECIMAL(15,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    discount_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    part_type VARCHAR(30),
    tdp_watt INT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vouchers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    discount_percent DECIMAL(5,2) NOT NULL,
    expires_at DATETIME,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(15,2) NOT NULL,
    discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    voucher_code VARCHAR(30),
    include_assembly BOOLEAN NOT NULL DEFAULT FALSE,
    status ENUM('DIPROSES','DITERIMA','DITOLAK') NOT NULL DEFAULT 'DIPROSES',
    notes VARCHAR(255),
    FOREIGN KEY (customer_id) REFERENCES users(id),
    FOREIGN KEY (voucher_code) REFERENCES vouchers(code)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    product_name VARCHAR(150) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Kas toko: amount positif = pemasukan, negatif = pengeluaran. Saldo kas = SUM(amount)
CREATE TABLE IF NOT EXISTS cash_transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    type VARCHAR(30) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    notes VARCHAR(255)
) ENGINE=InnoDB;

-- Akun awal untuk testing
INSERT IGNORE INTO users (username, password, full_name, role, balance) VALUES
('admin', 'admin123', 'Admin Toko', 'ADMIN', 0),
('budi', 'budi123', 'Budi Santoso', 'CUSTOMER', 5000000);

-- Modal awal kas toko (untuk testing restock)
INSERT IGNORE INTO cash_transactions (id, type, amount, notes)
VALUES (1, 'MODAL_AWAL', 100000000, 'Modal awal kas toko');

INSERT IGNORE INTO vouchers (code, discount_percent, expires_at, active) VALUES
('HEMAT10', 10, '2027-12-31 23:59:59', TRUE),
('PROMO20', 20, '2027-12-31 23:59:59', TRUE);

-- Produk non-part
INSERT IGNORE INTO products (id, category, name, description, item_condition, selling_price, cost_price, stock, discount_percent, active, part_type, tdp_watt) VALUES
(1, 'LAPTOP', 'Laptop Ultrabook i5 16GB/512GB', 'Intel Core i5, RAM 16GB, SSD 512GB, layar 14 inch', 'BARU', 9500000, 8500000, 5, 0, TRUE, NULL, NULL),
(2, 'LAPTOP', 'Laptop Gaming RTX 4060', 'Intel Core i7, RAM 16GB, SSD 512GB, layar 15.6 inch', 'BARU', 16500000, 14500000, 3, 0, TRUE, NULL, NULL),
(3, 'PREBUILT', 'PC Office Core i3 Gen 12', 'Core i3-12100, RAM 8GB, SSD 256GB', 'BARU', 5500000, 4800000, 4, 0, TRUE, NULL, NULL),
(4, 'PREBUILT', 'PC Gaming Mid-Range RTX 5060', 'Ryzen 5 7600, RAM 16GB DDR5, SSD 1TB, RTX 5060', 'BARU', 14500000, 12500000, 2, 0, TRUE, NULL, NULL),
(5, 'PERIPHERAL', 'Monitor 24 inch IPS 75Hz', 'Panel IPS Full HD, HDMI', 'BARU', 1500000, 1200000, 10, 0, TRUE, NULL, NULL),
(6, 'PERIPHERAL', 'Keyboard Mechanical', 'Switch blue, layout full size', 'BARU', 450000, 350000, 15, 0, TRUE, NULL, NULL),
(7, 'PERIPHERAL', 'Mouse Gaming', 'Sensor optik 6400 DPI, kabel USB', 'BARU', 250000, 180000, 20, 0, TRUE, NULL, NULL);

-- PC Part
INSERT IGNORE INTO products (id, category, name, description, item_condition, selling_price, cost_price, stock, discount_percent, active, part_type, tdp_watt) VALUES
(10, 'PC_PART', 'AMD Ryzen 5 7600', 'Socket AM5, 6 Core 12 Thread', 'BARU', 3500000, 3100000, 8, 0, TRUE, 'CPU', 65),
(11, 'PC_PART', 'Intel Core i5-14400F', 'Socket LGA1700, 10 Core 16 Thread', 'BARU', 3300000, 2900000, 8, 0, TRUE, 'CPU', 65),
(12, 'PC_PART', 'Motherboard B650 AM5 DDR5 mATX', 'Socket AM5, dukungan RAM DDR5, form factor mATX', 'BARU', 2200000, 1900000, 6, 0, TRUE, 'Motherboard', 30),
(13, 'PC_PART', 'Motherboard H610 LGA1700 DDR4 ATX', 'Socket LGA1700, dukungan RAM DDR4, form factor ATX', 'BARU', 1400000, 1150000, 6, 0, TRUE, 'Motherboard', 30),
(14, 'PC_PART', 'RAM 16GB DDR5 6000MHz', 'Dual channel DDR5', 'BARU', 1100000, 900000, 12, 0, TRUE, 'RAM', 5),
(15, 'PC_PART', 'RAM 16GB DDR4 3200MHz', 'Dual channel DDR4', 'BARU', 650000, 520000, 12, 0, TRUE, 'RAM', 5),
(16, 'PC_PART', 'NVIDIA RTX 4060', '8GB GDDR6, PCIe 4.0', 'BARU', 5200000, 4600000, 4, 0, TRUE, 'GPU', 115),
(17, 'PC_PART', 'AMD RX 7600', '8GB GDDR6, PCIe 4.0', 'BARU', 4300000, 3800000, 4, 0, TRUE, 'GPU', 165),
(18, 'PC_PART', 'SSD NVMe 1TB', 'M.2 PCIe Gen 4', 'BARU', 1100000, 900000, 15, 0, TRUE, 'Storage', 5),
(19, 'PC_PART', 'PSU 500W 80+ Gold', 'Daya 500W efisiensi 80+ Gold', 'BARU', 900000, 720000, 8, 0, TRUE, 'PSU', 500),
(20, 'PC_PART', 'PSU 650W 80+ Bronze', 'Daya 650W efisiensi 80+ Bronze', 'BARU', 850000, 680000, 8, 0, TRUE, 'PSU', 650),
(21, 'PC_PART', 'Casing Mid-Tower ATX (Include 3 Fan)', 'Mendukung ATX, mATX, ITX', 'BARU', 750000, 600000, 6, 0, TRUE, 'Casing', 10),
(22, 'PC_PART', 'CPU Cooler AM5', 'Tower air cooler khusus AM5', 'BARU', 300000, 220000, 10, 0, TRUE, 'CPU Cooler', 5),
(23, 'PC_PART', 'CPU Cooler Universal AM4/AM5/LGA1700', 'Tower air cooler universal', 'BARU', 400000, 300000, 10, 0, TRUE, 'CPU Cooler', 5);
