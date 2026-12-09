-- ====================================================================
-- Expense Tracker – Data Structures & Algorithms Based Management System
-- Normalized MySQL Database Schema & Sample Data
-- ====================================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS expense_tracker_db;
USE expense_tracker_db;

-- Drop tables in reverse order of foreign keys
DROP TABLE IF EXISTS budgets;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- 1. Users Table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Categories Table
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    type ENUM('INCOME', 'EXPENSE') NOT NULL DEFAULT 'EXPENSE',
    color_code VARCHAR(10) DEFAULT '#4F46E5',
    icon VARCHAR(30) DEFAULT 'tag'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Transactions Table
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    description VARCHAR(255) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    type ENUM('INCOME', 'EXPENSE') NOT NULL,
    category_id INT NOT NULL,
    payment_method ENUM('Cash', 'UPI', 'Credit Card', 'Debit Card', 'Bank Transfer') NOT NULL DEFAULT 'UPI',
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    INDEX idx_user_date (user_id, transaction_date),
    INDEX idx_amount (amount)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Budgets Table
CREATE TABLE budgets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    month INT NOT NULL CHECK (month BETWEEN 1 AND 12),
    year INT NOT NULL CHECK (year >= 2000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_cat_month_year (user_id, category_id, month, year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====================================================================
-- Sample Data (Realistic Fintech Transactions in Indian Rupees - ₹)
-- ====================================================================

-- Default User
INSERT INTO users (id, name, email, password) VALUES
(1, 'Mani Kumar', 'mani@example.com', 'hashed_pass_123');

-- Default Categories
INSERT INTO categories (id, name, type, color_code, icon) VALUES
(1, 'Salary', 'INCOME', '#10B981', 'briefcase'),
(2, 'Freelance', 'INCOME', '#059669', 'laptop'),
(3, 'Food & Dining', 'EXPENSE', '#EF4444', 'utensils'),
(4, 'Rent & Housing', 'EXPENSE', '#F59E0B', 'home'),
(5, 'Travel & Transport', 'EXPENSE', '#3B82F6', 'car'),
(6, 'Education & Books', 'EXPENSE', '#8B5CF6', 'book'),
(7, 'Bills & Utilities', 'EXPENSE', '#EC4899', 'zap'),
(8, 'Entertainment', 'EXPENSE', '#6366F1', 'film'),
(9, 'Shopping', 'EXPENSE', '#14B8A6', 'shopping-bag'),
(10, 'Healthcare', 'EXPENSE', '#F97316', 'heart-pulse');

-- Initial Transactions
INSERT INTO transactions (id, user_id, description, amount, type, category_id, payment_method, transaction_date) VALUES
(1,  1, 'Monthly Salary Credit', 65000.00, 'INCOME',  1, 'Bank Transfer', '2026-10-01'),
(2,  1, 'Apartment Monthly Rent', 18000.00, 'EXPENSE', 4, 'Bank Transfer', '2026-10-02'),
(3,  1, 'Grocery Restock at D-Mart', 4250.00, 'EXPENSE', 3, 'UPI', '2026-10-03'),
(4,  1, 'Electricity & Water Bill', 2150.00, 'EXPENSE', 7, 'UPI', '2026-10-04'),
(5,  1, 'Swiggy Dinner Order', 320.00, 'EXPENSE', 3, 'UPI', '2026-10-04'),
(6,  1, 'Freelance UI Design Project', 12000.00, 'INCOME',  2, 'Bank Transfer', '2026-10-05'),
(7,  1, 'Uber Commute to Office', 250.00, 'EXPENSE', 5, 'UPI', '2026-10-05'),
(8,  1, 'Algorithm & DSA Textbooks', 800.00, 'EXPENSE', 6, 'Debit Card', '2026-10-06'),
(9,  1, 'Weekend Movie & Popcorn', 450.00, 'EXPENSE', 8, 'Credit Card', '2026-10-06'),
(10, 1, 'Local Metro/Bus Pass', 50.00, 'EXPENSE', 5, 'Cash', '2026-10-07'),
(11, 1, 'Pharmacy & Health Vitamins', 620.00, 'EXPENSE', 10, 'UPI', '2026-10-07'),
(12, 1, 'Zomato Lunch with Team', 480.00, 'EXPENSE', 3, 'UPI', '2026-10-07');

-- Monthly Category Budgets (October 2026)
INSERT INTO budgets (user_id, category_id, amount, month, year) VALUES
(1, 3, 8000.00, 10, 2026), -- Food: ₹8,000
(1, 4, 18000.00, 10, 2026), -- Rent: ₹18,000
(1, 5, 4000.00, 10, 2026), -- Travel: ₹4,000
(1, 7, 3000.00, 10, 2026), -- Bills: ₹3,000
(1, 8, 2500.00, 10, 2026), -- Entertainment: ₹2,500
(1, 9, 5000.00, 10, 2026); -- Shopping: ₹5,000
