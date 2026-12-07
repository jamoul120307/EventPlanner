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
(1, 'גן הרימון', 'אולם וגן אירועים', 'חיפה', 'נועה לוי', '050-000-0101', 'noa@rimon.example', 'דרך הים 12, חיפה'),
(2, 'אור בפריים', 'צילום', 'תל אביב', 'איתי כהן', '050-000-0102', 'itai@frame.example', 'רחוב הרצל 24, תל אביב'),
(3, 'קצב הערב', 'מוזיקה ותקליטנות', 'חיפה', 'דניאל רז', '050-000-0103', 'daniel@rhythm.example', 'שדרות הנשיא 18, חיפה'),
(4, 'טעם של חג', 'קייטרינג', 'נתניה', 'מיה הדר', '050-000-0104', 'maya@taste.example', 'רחוב הנרקיס 7, נתניה'),
(5, 'פרחי העונה', 'עיצוב ופרחים', 'ירושלים', 'יעל גפן', '050-000-0105', 'yael@flowers.example', 'רחוב הגפן 15, ירושלים'),
(6, 'רגע מתוק', 'עוגות וקינוחים', 'נצרת', 'רוני חורי', '050-000-0106', 'roni@sweet.example', 'רחוב המעיין 9, נצרת');
