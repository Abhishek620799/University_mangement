CREATE DATABASE IF NOT EXISTS ums_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'ums_user'@'localhost' IDENTIFIED BY 'change_me_in_env';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP, REFERENCES
    ON ums_db.*
    TO 'ums_user'@'localhost';

FLUSH PRIVILEGES;

USE ums_db;
