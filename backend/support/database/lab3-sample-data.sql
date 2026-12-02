-- Idempotent sample data for the Customer -> Delivery Lab 03 workflow.
-- Run after Customer and Delivery services have created the lab2_* tables.

INSERT INTO lab2_customers (name, phone, email, address, password_hash)
SELECT 'Nguyen Minh Anh', '0901000001', 'lab3.anh@example.test', '12 Nguyen Trai, Ha Noi', NULL
WHERE NOT EXISTS (SELECT 1 FROM lab2_customers WHERE email = 'lab3.anh@example.test');

INSERT INTO lab2_customers (name, phone, email, address, password_hash)
SELECT 'Tran Quoc Bao', '0901000002', 'lab3.bao@example.test', '25 Le Loi, Da Nang', NULL
WHERE NOT EXISTS (SELECT 1 FROM lab2_customers WHERE email = 'lab3.bao@example.test');

INSERT INTO lab2_customers (name, phone, email, address, password_hash)
SELECT 'Le Thu Ha', '0901000003', 'lab3.ha@example.test', '8 Tran Phu, Hue', NULL
WHERE NOT EXISTS (SELECT 1 FROM lab2_customers WHERE email = 'lab3.ha@example.test');

INSERT INTO lab2_customers (name, phone, email, address, password_hash)
SELECT 'Pham Gia Huy', '0901000004', 'lab3.huy@example.test', '40 Vo Van Tan, Ho Chi Minh City', NULL
WHERE NOT EXISTS (SELECT 1 FROM lab2_customers WHERE email = 'lab3.huy@example.test');

INSERT INTO lab2_customers (name, phone, email, address, password_hash)
SELECT 'Do Ngoc Linh', '0901000005', 'lab3.linh@example.test', '6 Bach Dang, Can Tho', NULL
WHERE NOT EXISTS (SELECT 1 FROM lab2_customers WHERE email = 'lab3.linh@example.test');

INSERT INTO lab2_customer_addresses (customer_id, saved_address)
SELECT customer.id, customer.address
FROM lab2_customers customer
WHERE customer.email LIKE 'lab3.%@example.test'
  AND NOT EXISTS (
      SELECT 1
      FROM lab2_customer_addresses saved
      WHERE saved.customer_id = customer.id
        AND saved.saved_address = customer.address
  );

INSERT INTO lab2_deliveries
    (tracking_code, customer_id, pickup_address, delivery_address, weight, fee, status, created_at)
SELECT 'LAB3-DLV-0001', id, address, '18 Hang Bong, Ha Noi', 0.50, 20000, 'PENDING', CURRENT_TIMESTAMP
FROM lab2_customers WHERE email = 'lab3.anh@example.test'
  AND NOT EXISTS (SELECT 1 FROM lab2_deliveries WHERE tracking_code = 'LAB3-DLV-0001');

INSERT INTO lab2_deliveries
    (tracking_code, customer_id, pickup_address, delivery_address, weight, fee, status, created_at)
SELECT 'LAB3-DLV-0002', id, address, '9 Bach Dang, Da Nang', 1.50, 25000, 'ASSIGNED', CURRENT_TIMESTAMP
FROM lab2_customers WHERE email = 'lab3.bao@example.test'
  AND NOT EXISTS (SELECT 1 FROM lab2_deliveries WHERE tracking_code = 'LAB3-DLV-0002');

INSERT INTO lab2_deliveries
    (tracking_code, customer_id, pickup_address, delivery_address, weight, fee, status, created_at)
SELECT 'LAB3-DLV-0003', id, address, '3 Le Loi, Hue', 2.00, 25000, 'IN_TRANSIT', CURRENT_TIMESTAMP
FROM lab2_customers WHERE email = 'lab3.ha@example.test'
  AND NOT EXISTS (SELECT 1 FROM lab2_deliveries WHERE tracking_code = 'LAB3-DLV-0003');

INSERT INTO lab2_deliveries
    (tracking_code, customer_id, pickup_address, delivery_address, weight, fee, status, created_at)
SELECT 'LAB3-DLV-0004', id, address, '22 Nguyen Hue, Ho Chi Minh City', 3.25, 35000, 'DELIVERED', CURRENT_TIMESTAMP
FROM lab2_customers WHERE email = 'lab3.huy@example.test'
  AND NOT EXISTS (SELECT 1 FROM lab2_deliveries WHERE tracking_code = 'LAB3-DLV-0004');

INSERT INTO lab2_deliveries
    (tracking_code, customer_id, pickup_address, delivery_address, weight, fee, status, created_at)
SELECT 'LAB3-DLV-0005', id, address, '15 Nguyen Van Cu, Can Tho', 1.00, 20000, 'PENDING', CURRENT_TIMESTAMP
FROM lab2_customers WHERE email = 'lab3.linh@example.test'
  AND NOT EXISTS (SELECT 1 FROM lab2_deliveries WHERE tracking_code = 'LAB3-DLV-0005');

INSERT INTO lab2_delivery_status_events (delivery_id, status, note, created_at)
SELECT delivery.id, delivery.status, 'Dữ liệu mẫu Lab 03', delivery.created_at
FROM lab2_deliveries delivery
WHERE delivery.tracking_code LIKE 'LAB3-DLV-%'
  AND NOT EXISTS (
      SELECT 1
      FROM lab2_delivery_status_events event
      WHERE event.delivery_id = delivery.id
        AND event.note = 'Dữ liệu mẫu Lab 03'
  );
