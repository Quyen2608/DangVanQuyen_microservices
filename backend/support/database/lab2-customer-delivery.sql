CREATE DATABASE IF NOT EXISTS deliverymanagementdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Replace both placeholders with local passwords before running this script.
CREATE USER IF NOT EXISTS 'customer_app'@'localhost'
    IDENTIFIED BY 'REPLACE_WITH_CUSTOMER_DB_PASSWORD';
CREATE USER IF NOT EXISTS 'delivery_app'@'localhost'
    IDENTIFIED BY 'REPLACE_WITH_DELIVERY_DB_PASSWORD';

GRANT ALL PRIVILEGES ON deliverymanagementdb.* TO 'customer_app'@'localhost';
GRANT ALL PRIVILEGES ON deliverymanagementdb.* TO 'delivery_app'@'localhost';

FLUSH PRIVILEGES;
