
-- ==========================================
-- CUSTOMERS
-- ==========================================

INSERT INTO customers (first_name, last_name, email)
VALUES
('John', 'Moyo', 'john@example.com'),
('Mary', 'Smith', 'mary@example.com'),
('Peter', 'Jones', 'peter@example.com'),
('Tinashe', 'Gomo', 'tinashe@example.com');


-- ==========================================
-- RECIPIENTS
-- ==========================================

INSERT INTO recipients
(customer_id, first_name, last_name, email, phone_number)
VALUES
(1, 'Alice', 'Moyo', 'alice@example.com', '+263771111111'),
(1, 'David', 'Moyo', 'david@example.com', '+263772222222'),
(2, 'Sarah', 'Smith', 'sarah@example.com', '+263773333333'),
(3, 'James', 'Jones', 'james@example.com', '+263774444444');


-- ==========================================
-- TRANSFERS
-- ==========================================

INSERT INTO transfers
(customer_id, recipient_id, amount, fee, total, status, created_at)
VALUES

(1, 1, 100.00, 3.00, 103.00, 'PENDING',
 CURRENT_TIMESTAMP - INTERVAL '2 hours'),

(1, 2, 50.00, 2.00, 52.00, 'PAID',
 CURRENT_TIMESTAMP - INTERVAL '2 days'),

(1, 1, 500.00, 15.00, 515.00, 'FAILED',
 CURRENT_TIMESTAMP - INTERVAL '5 days'),

(2, 3, 200.00, 6.00, 206.00, 'PENDING',
 CURRENT_TIMESTAMP - INTERVAL '3 hours'),

(2, 3, 10.00, 2.00, 12.00, 'CANCELLED',
 CURRENT_TIMESTAMP - INTERVAL '10 days'),

(3, 4, 1000.00, 30.00, 1030.00, 'PAID',
 CURRENT_TIMESTAMP - INTERVAL '1 day'),

(3, 4, 75.00, 2.25, 77.25, 'PENDING',
 CURRENT_TIMESTAMP - INTERVAL '30 minutes'),

(1, 2, 300.00, 9.00, 309.00, 'PAID',
 CURRENT_TIMESTAMP - INTERVAL '15 days'),

(2, 3, 150.00, 4.50, 154.50, 'FAILED',
 CURRENT_TIMESTAMP - INTERVAL '20 days'),

(3, 4, 20.00, 2.00, 22.00, 'CANCELLED',
 CURRENT_TIMESTAMP - INTERVAL '40 days');
