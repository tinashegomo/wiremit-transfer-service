-- ==========================================
-- WIREMIT TRANSFER SERVICE
-- DATABASE SCHEMA
-- UUID VERSION
-- ==========================================


-- ==========================================
-- CUSTOMERS TABLE
-- ==========================================

CREATE TABLE customers (

    customer_id UUID PRIMARY KEY,

    first_name VARCHAR(100) NOT NULL,

    last_name VARCHAR(100) NOT NULL,

    email VARCHAR(150) NOT NULL UNIQUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- ==========================================
-- RECIPIENTS TABLE
-- ==========================================

CREATE TABLE recipients (

    recipient_id UUID PRIMARY KEY,

    customer_id UUID NOT NULL,

    first_name VARCHAR(100) NOT NULL,

    last_name VARCHAR(100) NOT NULL,

    email VARCHAR(150),

    phone_number VARCHAR(30),

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_recipient_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id),

    CONSTRAINT uq_recipient_customer
        UNIQUE (recipient_id, customer_id)
);


-- ==========================================
-- TRANSFERS TABLE
-- ==========================================

CREATE TABLE transfers (

    transfer_id UUID PRIMARY KEY,

    customer_id UUID NOT NULL,

    recipient_id UUID NOT NULL,

    amount NUMERIC(12, 2) NOT NULL,

    fee NUMERIC(12, 2) NOT NULL,

    total NUMERIC(12, 2) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transfer_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id),

    CONSTRAINT fk_transfer_recipient_owner
        FOREIGN KEY (recipient_id, customer_id)
        REFERENCES recipients(recipient_id, customer_id),

    CONSTRAINT chk_transfer_amount
        CHECK (amount >= 10.00 AND amount <= 1000.00),

    CONSTRAINT chk_transfer_fee
        CHECK (fee >= 0.00),

    CONSTRAINT chk_transfer_total
        CHECK (total = amount + fee),

    CONSTRAINT chk_transfer_status
        CHECK (
            status IN (
                'PENDING',
                'PAID',
                'FAILED',
                'CANCELLED'
            )
        )
);


-- ==========================================
-- INDEXES
-- ==========================================

CREATE INDEX idx_transfers_customer_id
    ON transfers(customer_id);

CREATE INDEX idx_transfers_recipient_id
    ON transfers(recipient_id);

CREATE INDEX idx_transfers_status_created_at
    ON transfers(status, created_at DESC);
