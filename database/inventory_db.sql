-- Inventory Database Schema for Stock Management System

CREATE DATABASE IF NOT EXISTS `inventory_db`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `inventory_db`;

-- --------------------------------------------------------
-- Table: users
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `users` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `role` VARCHAR(30) NOT NULL DEFAULT 'Inventory Staff',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_users_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `users` (`username`, `password`, `role`) VALUES
  ('admin', 'admin123', 'Administrator'),
  ('staff', 'staff123', 'Inventory Staff')
ON DUPLICATE KEY UPDATE `role` = VALUES(`role`);

-- --------------------------------------------------------
-- Table: products
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `products` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(120) NOT NULL,
  `category` VARCHAR(60) NOT NULL,
  `quantity` INT NOT NULL DEFAULT 0,
  `price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  `description` TEXT,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `products` (`name`, `category`, `quantity`, `price`, `description`) VALUES
  ('HP EliteBook 840 G10', 'Electronics', 14, 1299.00, '14-inch business laptop, 16GB RAM, 512GB NVMe SSD'),
  ('USB-C Braided Cable (2m)', 'Accessories', 3, 14.99, '100W fast charging & high-speed data transfer'),
  ('Logitech MX Master 3S', 'Peripherals', 22, 99.50, 'Wireless ergonomic mouse with quiet clicks'),
  ('Keychron K2 Mechanical Keyboard', 'Peripherals', 7, 89.00, 'Compact 75% wireless keyboard, tactile switches'),
  ('Dell UltraSharp 27" 4K Monitor', 'Electronics', 0, 549.00, 'IPS USB-C hub display with 99% sRGB color'),
  ('Ergonomic Mesh Office Chair', 'Furniture', 11, 279.00, 'Adjustable lumbar support and breathable headrest'),
  ('A4 Copy Paper (500 Sheets)', 'Office Supplies', 48, 8.50, '80gsm bright white multipurpose printer paper'),
  ('Anker 7-in-1 USB-C Hub', 'Accessories', 4, 34.99, 'HDMI 4K, SD card reader, 100W PD pass-through');
