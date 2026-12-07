-- EventPlanner, Group 7, Assignment 2 Part D.
-- Fictional demonstration suppliers. Safe to re-run: edited data is preserved.
CREATE DATABASE IF NOT EXISTS eventplanner CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eventplanner;
CREATE TABLE IF NOT EXISTS suppliers (
  id BIGINT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  category VARCHAR(80) NOT NULL,
  city VARCHAR(80) NOT NULL,
  contact_name VARCHAR(100) NOT NULL,
  phone VARCHAR(30) NOT NULL,
  email VARCHAR(254) NOT NULL,
  address VARCHAR(255) NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;
INSERT IGNORE INTO suppliers (id, name, category, city, contact_name, phone, email, address) VALUES
(1, 'Rimon Garden', 'Event venue and garden', 'Haifa', 'Noa Levi', '050-000-0101', 'noa@rimon.example', '12 Sea Road, Haifa'),
(2, 'Light in Frame', 'Photography', 'Tel Aviv', 'Itai Cohen', '050-000-0102', 'itai@frame.example', '24 Herzl Street, Tel Aviv'),
(3, 'Evening Rhythm', 'Music and DJ services', 'Haifa', 'Daniel Raz', '050-000-0103', 'daniel@rhythm.example', '18 Hanassi Boulevard, Haifa'),
(4, 'Holiday Taste', 'Catering', 'Netanya', 'Maya Hadar', '050-000-0104', 'maya@taste.example', '7 Narcissus Street, Netanya'),
(5, 'Seasonal Flowers', 'Design and flowers', 'Jerusalem', 'Yael Gefen', '050-000-0105', 'yael@flowers.example', '15 Vine Street, Jerusalem'),
(6, 'Sweet Moment', 'Cakes and desserts', 'Nazareth', 'Roni Khoury', '050-000-0106', 'roni@sweet.example', '9 Spring Street, Nazareth');
