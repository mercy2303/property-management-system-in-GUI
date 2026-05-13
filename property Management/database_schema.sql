-- Run this script in MySQL to create the required tables

CREATE DATABASE IF NOT EXISTS property_management;
USE property_management;

-- Users table for authentication
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'user'
);

-- Properties table
CREATE TABLE properties (
    id INT AUTO_INCREMENT PRIMARY KEY,
    address VARCHAR(255) NOT NULL,
    type ENUM('APARTMENT', 'HOUSE', 'CONDO', 'OFFICE') NOT NULL,
    rent_amount DECIMAL(10,2) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    image_url VARCHAR(512) DEFAULT ''
);

-- Tenants table
CREATE TABLE tenants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    date_of_birth DATE
);

-- Leases table
CREATE TABLE leases (
    id INT AUTO_INCREMENT PRIMARY KEY,
    property_id INT NOT NULL,
    tenant_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    monthly_rent DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (property_id) REFERENCES properties(id),
    FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

-- Payments table
CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    lease_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    status ENUM('PENDING', 'COMPLETED', 'FAILED') DEFAULT 'PENDING',
    FOREIGN KEY (lease_id) REFERENCES leases(id)
);

-- Maintenance requests table
CREATE TABLE maintenance_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    property_id INT NOT NULL,
    description TEXT NOT NULL,
    request_date DATE NOT NULL,
    is_resolved BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (property_id) REFERENCES properties(id)
);

-- Expenses table
CREATE TABLE IF NOT EXISTS expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    property_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    expense_date DATE NOT NULL,
    category VARCHAR(100),
    description TEXT,
    FOREIGN KEY (property_id) REFERENCES properties(id)
);

-- Insert sample data
INSERT INTO users (username, password, role) VALUES
('admin', 'password', 'admin'),
('manager', 'password', 'manager');

INSERT INTO properties (address, type, rent_amount, is_available, image_url) VALUES
('123 Main St, Apt 1', 'APARTMENT', 1200.00, TRUE, 'resources/images/aaa.png'),
('456 Oak Ave, House', 'HOUSE', 2500.00, TRUE, 'resources/images/hhh.png'),
('789 Pine St, Condo', 'CONDO', 1800.00, FALSE, 'resources/images/ccc.png'),
('101 Skyline Blvd, Office', 'OFFICE', 3500.00, TRUE, 'resources/images/ooo.png');

INSERT INTO tenants (name, email, phone, date_of_birth) VALUES
('John Doe', 'john@example.com', '555-1234', '1985-05-15'),
('Jane Smith', 'jane@example.com', '555-5678', '1990-08-22');

INSERT INTO leases (property_id, tenant_id, start_date, end_date, monthly_rent) VALUES
(1, 1, '2024-01-01', '2024-12-31', 1200.00),
(2, 2, '2024-02-01', '2025-01-31', 2500.00);

INSERT INTO payments (lease_id, amount, payment_date, status) VALUES
(1, 1200.00, '2024-01-01', 'COMPLETED'),
(2, 2500.00, '2024-02-01', 'COMPLETED');

INSERT INTO maintenance_requests (property_id, description, request_date, is_resolved) VALUES
(1, 'Leaky faucet in kitchen', '2024-03-15', FALSE),
(2, 'Broken window in living room', '2024-04-10', TRUE);