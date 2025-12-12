-- V2__seed_data.sql - Inserts required configuration and test data

-- --- 1. SEED BIN BLOCKLIST / WHITELIST DATA (Dynamic Config Data) ---

INSERT INTO bin_blocklist (bin_prefix, reason) VALUES
('444444', 'Known for high fraud velocity'),
('900000', 'Geographic restriction');

INSERT INTO bin_whitelist (bin_prefix, reason) VALUES
('111111', 'Trusted partner/low risk issuer');


-- --- 2. SEED ENCRYPTED CARD DATA ---

INSERT INTO card (id, account_id, status, created_at) VALUES
(101, 300, 'ACTIVE', NOW()),
(102, 400, 'BLOCKED', NOW());


-- --- 3. SEED TRANSACTION HISTORY (Velocity Rule Data - FIXED TIME) ---

-- Use DATEADD('MINUTE', -X, NOW()) for reliable H2/Flyway compatibility.
INSERT INTO transactions (id, account_id, card_id, timestamp, amount, transaction_type, card_bin, is_fraud, triggered_rules) VALUES
(1, 300, 101, DATEADD('MINUTE', -5, NOW()), 10.00, 'CARD', '511111', FALSE, NULL),
(2, 300, 101, DATEADD('MINUTE', -4, NOW()), 15.00, 'CARD', '511111', FALSE, NULL),
(3, 300, 101, DATEADD('MINUTE', -3, NOW()), 20.00, 'CARD', '511111', FALSE, NULL),
(4, 300, 101, DATEADD('MINUTE', -2, NOW()), 25.00, 'CARD', '511111', FALSE, NULL),
(5, 300, 101, DATEADD('MINUTE', -1, NOW()), 30.00, 'CARD', '511111', FALSE, NULL);

ALTER TABLE transactions ALTER COLUMN id RESTART WITH 6;