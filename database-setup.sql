-- Database setup script for Real-Time Chat Backend

-- Create database
CREATE DATABASE IF NOT EXISTS chatdb;
USE chatdb;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_online BOOLEAN DEFAULT FALSE,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Messages table
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_delivered BOOLEAN DEFAULT FALSE,
    is_read BOOLEAN DEFAULT FALSE,
    INDEX idx_sender_receiver_timestamp (sender_id, receiver_id, timestamp),
    INDEX idx_timestamp (timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- User sessions table
CREATE TABLE IF NOT EXISTS user_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    session_id VARCHAR(255) NOT NULL UNIQUE,
    connected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sample users (password is 'password123' encrypted with BCrypt)
-- Note: These are optional test users, comment out for production

-- INSERT INTO users (username, email, password, is_online) VALUES
-- ('john_doe', 'john@example.com', '$2a$10$N9qo8uLOickgx2ZMr0e5xOZPJ9kLQXxn2zQ9K9hlXp0YqJczFjVPS', FALSE),
-- ('jane_doe', 'jane@example.com', '$2a$10$N9qo8uLOickgx2ZMr0e5xOZPJ9kLQXxn2zQ9K9hlXp0YqJczFjVPS', FALSE);
