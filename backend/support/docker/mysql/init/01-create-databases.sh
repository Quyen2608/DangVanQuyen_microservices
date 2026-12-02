#!/bin/bash
set -eu

mysql -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
CREATE DATABASE IF NOT EXISTS deliverymanagementdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS customer_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS delivery_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS driver_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS assignment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS payment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS employee_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'customer_app'@'%' IDENTIFIED BY '${CUSTOMER_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'delivery_app'@'%' IDENTIFIED BY '${DELIVERY_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'driver_app'@'%' IDENTIFIED BY '${DRIVER_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'assignment_app'@'%' IDENTIFIED BY '${ASSIGNMENT_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'payment_app'@'%' IDENTIFIED BY '${PAYMENT_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'employee_app'@'%' IDENTIFIED BY '${EMPLOYEE_DB_PASSWORD}';

GRANT ALL PRIVILEGES ON customer_db.* TO 'customer_app'@'%';
GRANT ALL PRIVILEGES ON delivery_db.* TO 'delivery_app'@'%';
GRANT ALL PRIVILEGES ON deliverymanagementdb.* TO 'customer_app'@'%';
GRANT ALL PRIVILEGES ON deliverymanagementdb.* TO 'delivery_app'@'%';
GRANT ALL PRIVILEGES ON driver_db.* TO 'driver_app'@'%';
GRANT ALL PRIVILEGES ON assignment_db.* TO 'assignment_app'@'%';
GRANT ALL PRIVILEGES ON payment_db.* TO 'payment_app'@'%';
GRANT ALL PRIVILEGES ON employee_db.* TO 'employee_app'@'%';
SQL
