-- ====================================================================
-- SMART INVENTORY MANAGEMENT SYSTEM - DATABASE SETUP SQL
-- ====================================================================
-- Course: CSH305C (Advanced Java) & CSH306C (Advanced Java Lab)
-- Database: MySQL via JDBC
-- ====================================================================

CREATE DATABASE IF NOT EXISTS smart_inventory;
USE smart_inventory;

-- 1. Users Table (for Owner Login & Sign Up)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL
);

-- 2. Items Table (Inventory: Item Name, Quantity, Cost Price, Selling Price)
CREATE TABLE IF NOT EXISTS items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    cost_price DOUBLE NOT NULL DEFAULT 0.0,
    selling_price DOUBLE NOT NULL DEFAULT 0.0
);

-- 3. Sales Table (Daily sales records: CP, SP, Quantity, Item Name, Profit)
CREATE TABLE IF NOT EXISTS sales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    cost_price DOUBLE NOT NULL,
    selling_price DOUBLE NOT NULL,
    total_revenue DOUBLE NOT NULL,
    total_cost DOUBLE NOT NULL,
    profit DOUBLE NOT NULL,
    sale_date DATE NOT NULL
);

-- Default Owner Account:
-- Username: admin
-- Password: 123
INSERT INTO users (username, password, name) 
VALUES ('admin', '123', 'Store Owner')
ON DUPLICATE KEY UPDATE username=username;

-- Sample Initial Inventory Items
INSERT INTO items (name, quantity, cost_price, selling_price) VALUES
('Wireless Mouse', 30, 250.0, 450.0),
('Gaming Keyboard', 15, 1100.0, 1850.0),
('USB-C Fast Cable', 50, 80.0, 199.0),
('Notebook A5', 80, 45.0, 90.0);
