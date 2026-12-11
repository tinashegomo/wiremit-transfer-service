
-- ==========================================
-- WIREMIT TRANSFER SERVICE
-- SAMPLE DATA
-- UUID VERSION
-- ==========================================


-- ==========================================
-- CUSTOMERS
-- ==========================================

INSERT INTO customers
(customer_id, first_name, last_name, email)
VALUES

('11111111-1111-1111-1111-111111111111',
 'John', 'Moyo', 'john@example.com'),

('22222222-2222-2222-2222-222222222222',
 'Mary', 'Smith', 'mary@example.com'),

('33333333-3333-3333-3333-333333333333',
 'Peter', 'Jones', 'peter@example.com'),

('44444444-4444-4444-4444-444444444444',
 'Tinashe', 'Gomo', 'tinashe@example.com');


-- ==========================================
-- RECIPIENTS
-- ==========================================

INSERT INTO recipients
(recipient_id, customer_id, first_name, last_name, email, phone_number)
VALUES

('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
 '11111111-1111-1111-1111-111111111111',
 'Alice', 'Moyo', 'alice@example.com', '+263771111111'),

('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
 '11111111-1111-1111-1111-111111111111',
 'David', 'Moyo', 'david@example.com', '+263772222222'),

('cccccccc-cccc-cccc-cccc-cccccccccccc',
 '22222222-2222-2222-2222-222222222222',
 'Sarah', 'Smith', 'sarah@example.com', '+263773333333'),

('dddddddd-dddd-dddd-dddd-dddddddddddd',
 '33333333-3333-3333-3333-333333333333',
 'James', 'Jones', 'james@example.com', '+263774444444');


-- ==========================================
-- TRANSFERS
-- ==========================================

INSERT INTO transfers
(transfer_id, customer_id, recipient_id, amount, fee, total, status, created_at)
VALUES

('10000000-0000-0000-0000-000000000001',
 '11111111-1111-1111-1111-111111111111',
 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
 100.00, 3.00, 103.00, 'PENDING',
 CURRENT_TIMESTAMP - INTERVAL '2 hours'),

('10000000-0000-0000-0000-000000000002',
 '11111111-1111-1111-1111-111111111111',
 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
 50.00, 2.00, 52.00, 'PAID',
 CURRENT_TIMESTAMP - INTERVAL '2 days'),

('10000000-0000-0000-0000-000000000003',
 '11111111-1111-1111-1111-111111111111',
 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
 500.00, 15.00, 515.00, 'FAILED',
 CURRENT_TIMESTAMP - INTERVAL '5 days'),

('10000000-0000-0000-0000-000000000004',
 '22222222-2222-2222-2222-222222222222',
 'cccccccc-cccc-cccc-cccc-cccccccccccc',
 200.00, 6.00, 206.00, 'PENDING',
 CURRENT_TIMESTAMP - INTERVAL '3 hours'),

('10000000-0000-0000-0000-000000000005',
 '22222222-2222-2222-2222-222222222222',
 'cccccccc-cccc-cccc-cccc-cccccccccccc',
 10.00, 2.00, 12.00, 'CANCELLED',
 CURRENT_TIMESTAMP - INTERVAL '10 days'),

('10000000-0000-0000-0000-000000000006',
 '33333333-3333-3333-3333-333333333333',
 'dddddddd-dddd-dddd-dddd-dddddddddddd',
 1000.00, 30.00, 1030.00, 'PAID',
 CURRENT_TIMESTAMP - INTERVAL '1 day'),

('10000000-0000-0000-0000-000000000007',
 '33333333-3333-3333-3333-333333333333',
 'dddddddd-dddd-dddd-dddd-dddddddddddd',
 75.00, 2.25, 77.25, 'PENDING',
 CURRENT_TIMESTAMP - INTERVAL '30 minutes'),

('10000000-0000-0000-0000-000000000008',
 '11111111-1111-1111-1111-111111111111',
 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
 300.00, 9.00, 309.00, 'PAID',
 CURRENT_TIMESTAMP - INTERVAL '15 days'),

('10000000-0000-0000-0000-000000000009',
 '22222222-2222-2222-2222-222222222222',
 'cccccccc-cccc-cccc-cccc-cccccccccccc',
 150.00, 4.50, 154.50, 'FAILED',
 CURRENT_TIMESTAMP - INTERVAL '20 days'),

('10000000-0000-0000-0000-000000000010',
 '33333333-3333-3333-3333-333333333333',
 'dddddddd-dddd-dddd-dddd-dddddddddddd',
 20.00, 2.00, 22.00, 'CANCELLED',
 CURRENT_TIMESTAMP - INTERVAL '40 days');
