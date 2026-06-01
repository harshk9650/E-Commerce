-- ============================================================
-- E-Commerce QA Test Database Schema
-- Run this once to set up the local test database
-- Usage: mysql -u root -p < schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS ecommerce_test;
USE ecommerce_test;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    status      ENUM('active', 'inactive', 'suspended') DEFAULT 'active',
    role        ENUM('customer', 'admin') DEFAULT 'customer',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Products table
CREATE TABLE IF NOT EXISTS products (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    price       DECIMAL(10,2) NOT NULL CHECK (price > 0),
    stock       INT DEFAULT 0,
    category    VARCHAR(100),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    total_amount  DECIMAL(10,2) NOT NULL CHECK (total_amount > 0),
    status        ENUM('pending','processing','shipped','delivered','cancelled') DEFAULT 'pending',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
);

-- Order items table
CREATE TABLE IF NOT EXISTS order_items (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    order_id    INT NOT NULL,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL CHECK (quantity > 0),
    unit_price  DECIMAL(10,2) NOT NULL CHECK (unit_price > 0),
    FOREIGN KEY (order_id)   REFERENCES orders(id)   ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
);

-- ============================================================
-- Seed data for tests
-- ============================================================

INSERT INTO users (first_name, last_name, email, password, status, role)
VALUES
    ('Test', 'QA', 'test_qa@automation.com', MD5('Test@1234'), 'active', 'customer'),
    ('Admin', 'User', 'admin@qaframework.com', MD5('Admin@1234'), 'active', 'admin'),
    ('John', 'Doe', 'john.doe@test.com', MD5('John@1234'), 'active', 'customer')
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;

INSERT INTO products (name, description, price, stock, category)
VALUES
    ('Java Programming Book', 'Core Java for beginners', 499.00, 50, 'Books'),
    ('Laptop Stand', 'Ergonomic laptop stand', 1299.00, 20, 'Accessories'),
    ('Mechanical Keyboard', 'Tactile switches, RGB', 3499.00, 15, 'Electronics'),
    ('Wireless Mouse', 'Silent clicks, 1600 DPI', 799.00, 30, 'Electronics'),
    ('USB-C Hub', '7-in-1 multiport hub', 1999.00, 25, 'Accessories');

INSERT INTO orders (user_id, total_amount, status)
SELECT id, 1798.00, 'delivered' FROM users WHERE email = 'test_qa@automation.com'
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;
