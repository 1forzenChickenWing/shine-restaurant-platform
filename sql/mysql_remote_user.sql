-- MySQL remote user for the sky_take_out application.
-- Run this inside the MySQL container or with a MySQL admin account.
--
-- Example:
-- docker exec -i <mysql-container-name> mysql -uroot -p<root-password> < /path/mysql_remote_user.sql

CREATE DATABASE IF NOT EXISTS sky_take_out
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'sky'@'%' IDENTIFIED BY 'sky123456';
ALTER USER 'sky'@'%' IDENTIFIED BY 'sky123456';

GRANT ALL PRIVILEGES ON sky_take_out.* TO 'sky'@'%';
FLUSH PRIVILEGES;
