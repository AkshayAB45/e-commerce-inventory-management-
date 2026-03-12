-- ===========================================
-- E-Commerce Inventory Management System
-- Schema + Mock Data (MySQL compatible)
-- For H2 this runs via data.sql automatically
-- ===========================================

-- Drop tables if they exist (in correct FK order)
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS category;

-- ----------------------------------------
-- TABLE: category
-- ----------------------------------------
CREATE TABLE category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT
);

-- ----------------------------------------
-- TABLE: product
-- ----------------------------------------
CREATE TABLE product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(200) NOT NULL,
    sku         VARCHAR(50)  NOT NULL UNIQUE,
    price       DECIMAL(10, 2) NOT NULL,
    category_id BIGINT,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL
);

-- ----------------------------------------
-- TABLE: inventory
-- ----------------------------------------
CREATE TABLE inventory (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id          BIGINT NOT NULL UNIQUE,
    quantity_in_stock   INT    NOT NULL DEFAULT 0,
    warehouse_location  VARCHAR(100),
    last_updated        TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE
);

-- ----------------------------------------
-- MOCK DATA: Categories
-- ----------------------------------------
INSERT INTO category (name, description) VALUES
('Electronics',   'Gadgets, devices, and accessories'),
('Clothing',      'Apparel for men, women, and children'),
('Home & Garden', 'Furniture, decor, and outdoor living'),
('Sports',        'Equipment and apparel for all sports'),
('Books',         'Fiction, non-fiction, and textbooks');

-- ----------------------------------------
-- MOCK DATA: Products
-- ----------------------------------------
INSERT INTO product (name, sku, price, category_id) VALUES
('Wireless Bluetooth Headphones',  'ELEC-WBH-001', 89.99,  1),
('4K Smart TV 55"',                'ELEC-TV4-002',  599.99, 1),
('USB-C Charging Cable 6ft',       'ELEC-USB-003',  12.99,  1),
('Men''s Classic Fit T-Shirt',     'CLTH-MCT-001',  24.99,  2),
('Women''s Running Leggings',      'CLTH-WRL-002',  49.99,  2),
('Yoga Mat Premium',               'SPRT-YMP-001',  34.99,  4),
('Stainless Steel Water Bottle',   'HOME-SWB-001',  19.99,  3),
('Ceramic Plant Pot Set',          'HOME-CPP-002',  29.99,  3),
('Introduction to Algorithms',     'BOOK-ITA-001',  54.99,  5),
('The Great Gatsby',               'BOOK-TGG-002',  12.99,  5);

-- ----------------------------------------
-- MOCK DATA: Inventory
-- ----------------------------------------
INSERT INTO inventory (product_id, quantity_in_stock, warehouse_location) VALUES
(1,  150, 'Warehouse A - Shelf 3B'),
(2,  42,  'Warehouse A - Shelf 1A'),
(3,  500, 'Warehouse B - Bin 12'),
(4,  200, 'Warehouse B - Shelf 5C'),
(5,  175, 'Warehouse B - Shelf 5D'),
(6,  95,  'Warehouse C - Floor 2'),
(7,  320, 'Warehouse C - Shelf 8A'),
(8,  60,  'Warehouse C - Shelf 8B'),
(9,  80,  'Warehouse A - Shelf 9A'),
(10, 110, 'Warehouse A - Shelf 9B');
