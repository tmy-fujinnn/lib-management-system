-- ============================================================
-- Library Management System - Database Setup
-- Run this script in MySQL before launching the application
-- ============================================================

CREATE DATABASE IF NOT EXISTS library_ms;
USE library_ms;

-- Users table (login accounts)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,   -- stored as SHA-256 hash
    role ENUM('admin', 'user') DEFAULT 'user',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Books table
CREATE TABLE IF NOT EXISTS books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(150) NOT NULL,
    genre VARCHAR(80),
    publisher VARCHAR(150),
    year_published INT,
    copies_total INT DEFAULT 1,
    copies_available INT DEFAULT 1,
    added_by VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Borrow records
CREATE TABLE IF NOT EXISTS borrow_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    username VARCHAR(50) NOT NULL,
    borrow_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    status ENUM('borrowed','returned','overdue') DEFAULT 'borrowed',
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

-- Default admin account  (password: Admin@123  hashed with SHA-256)
INSERT IGNORE INTO users (username, password, role)
VALUES ('admin', SHA2('Admin@123', 256), 'admin');

-- Sample books
INSERT IGNORE INTO books (isbn, title, author, genre, publisher, year_published, copies_total, copies_available, added_by)
VALUES
('978-0-06-112008-4', 'To Kill a Mockingbird', 'Harper Lee',       'Fiction',        'HarperCollins', 1960, 3, 3, 'admin'),
('978-0-7432-7356-5', '1984',                  'George Orwell',    'Dystopian',      'Signet Classics',1949, 2, 2, 'admin'),
('978-0-7432-7357-2', 'The Great Gatsby',      'F. Scott Fitzgerald','Classic',      'Scribner',      1925, 2, 2, 'admin'),
('978-0-14-028329-7', 'Of Mice and Men',       'John Steinbeck',   'Fiction',        'Penguin Books', 1937, 2, 2, 'admin'),
('978-0-06-093546-9', 'To Kill a Mockingbird', 'Harper Lee',       'Fiction',        'HarperCollins', 1960, 1, 1, 'admin');
