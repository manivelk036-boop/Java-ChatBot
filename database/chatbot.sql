-- Create database if not exists
CREATE DATABASE IF NOT EXISTS chatbot_db;
USE chatbot_db;

-- The tables will be auto-created by Spring Boot's Hibernate setting (ddl-auto=update),
-- but here is the manual SQL DDL structure for your documentation/reference.

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'USER',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. FAQs Table
CREATE TABLE IF NOT EXISTS faqs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    category VARCHAR(100) DEFAULT 'General',
    keywords TEXT
);

-- 3. Chat History Table
CREATE TABLE IF NOT EXISTS chat_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    response TEXT NOT NULL,
    sentiment VARCHAR(50),
    intent VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Default Admin Seed (Password is 'admin123' BCrypt hashed)
-- Note: The Spring Boot app seeds this automatically if the user table is empty,
-- but you can also insert it manually if needed:
-- INSERT INTO users (name, email, password, role) VALUES ('Admin', 'admin@chatbot.com', '$2a$10$tZg/Pms.fM8894JbU.sA.OB4B314P2hQf9.p29Y02l9x.7.t.wL12', 'ADMIN');
