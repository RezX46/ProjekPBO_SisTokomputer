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

-- Satu tabel untuk semua produk, kolom yang tidak dipakai bernilai NULL
CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category ENUM('LAPTOP','PREBUILT','PERIPHERAL','PC_PART') NOT NULL,
    name VARCHAR(150) NOT NULL,
    item_condition ENUM('BARU','BEKAS') NOT NULL DEFAULT 'BARU',
    selling_price DECIMAL(15,2) NOT NULL,
    cost_price DECIMAL(15,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    warranty_months INT NOT NULL DEFAULT 0,
    discount_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    -- Laptop
    cpu_spec VARCHAR(100),
    ram_spec VARCHAR(100),
    storage_spec VARCHAR(100),
    gpu_spec VARCHAR(100),
    screen_size DECIMAL(4,1),
    -- PC Pre-built
    spec_description VARCHAR(255),
    case_info VARCHAR(100),
    psu_info VARCHAR(100),
    -- Peripheral
    peripheral_type VARCHAR(50),
    connection_type VARCHAR(50),
    -- PC Part
    part_type VARCHAR(30),
    tdp_watt INT
) ENGINE=InnoDB;

-- Spek kompatibilitas part, mis. socket=AM5 (boleh lebih dari satu per key)
CREATE TABLE IF NOT EXISTS part_specs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    spec_key VARCHAR(50) NOT NULL,
    spec_value VARCHAR(50) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS suppliers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_info VARCHAR(150),
    supplies_used_items BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vouchers (
    code VARCHAR(30) PRIMARY KEY,
    discount_type ENUM('PERCENT','FIXED') NOT NULL,
    discount_value DECIMAL(15,2) NOT NULL,
    min_purchase DECIMAL(15,2) NOT NULL DEFAULT 0,
    expiry_date DATE,
    remaining_quota INT NOT NULL DEFAULT 0,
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
    has_compatibility_warning BOOLEAN NOT NULL DEFAULT FALSE,
    status ENUM('MENUNGGU_KONFIRMASI','DIPROSES','DIRAKIT','DIKIRIM_SIAP',
                'SELESAI','DIBATALKAN','DITOLAK') NOT NULL DEFAULT 'MENUNGGU_KONFIRMASI',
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

CREATE TABLE IF NOT EXISTS supplier_purchases (
    id INT AUTO_INCREMENT PRIMARY KEY,
    supplier_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(15,2) NOT NULL,
    delivery_progress INT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS supplier_purchase_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    purchase_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (purchase_id) REFERENCES supplier_purchases(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS buyback_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    product_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    condition_notes VARCHAR(255),
    proposed_price DECIMAL(15,2) NOT NULL,
    approved_price DECIMAL(15,2),
    status VARCHAR(30) NOT NULL DEFAULT 'MENUNGGU',
    FOREIGN KEY (customer_id) REFERENCES users(id),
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
