CREATE DATABASE IF NOT EXISTS mg_motor_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'mg_admin'@'localhost' IDENTIFIED BY 'AdminPass2025*';
GRANT ALL PRIVILEGES ON mg_motor_db.* TO 'mg_admin'@'localhost';
FLUSH PRIVILEGES;
