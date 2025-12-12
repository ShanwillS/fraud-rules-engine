-- V1__initial_schema.sql

-- 1. Card Table (PCI Compliance)
CREATE TABLE card (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL
);

-- 2. Transaction Table (History and Final Result)
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL,
    card_id BIGINT REFERENCES card(id),

    timestamp TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,

    -- Transaction context fields
    recipient_account_id BIGINT,
    channel VARCHAR(50),
    location_country VARCHAR(50),
    location_city VARCHAR(50),
    ip_address VARCHAR(45),
    device_id VARCHAR(100),
    card_bin VARCHAR(6),

    -- Fraud result fields (Audit Log)
    is_fraud BOOLEAN NOT NULL DEFAULT FALSE,
    triggered_rules TEXT
);

-- 3. Fraud Event Audit Table (Simulating Event Bus Dispatch)
CREATE TABLE fraud_event_audit (
    id BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT NOT NULL REFERENCES transactions(id),
    event_type VARCHAR(50) NOT NULL,
    triggered_rules VARCHAR(255) NOT NULL,
    dispatched_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- 4. BIN Blocklist Table
CREATE TABLE bin_blocklist (
    id BIGSERIAL PRIMARY KEY,
    bin_prefix VARCHAR(6) UNIQUE NOT NULL,
    reason VARCHAR(255)
);

-- 5. BIN Whitelist Table
CREATE TABLE bin_whitelist (
    id BIGSERIAL PRIMARY KEY,
    bin_prefix VARCHAR(6) UNIQUE NOT NULL,
    reason VARCHAR(255)
);

-- Indexes for performance
CREATE INDEX idx_transactions_account_id ON transactions(account_id);
CREATE INDEX idx_transactions_timestamp ON transactions(timestamp);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);
CREATE INDEX idx_event_audit_tx_id ON fraud_event_audit(transaction_id);