ALTER TABLE payment_refund
    ADD COLUMN plan_name VARCHAR(100) NULL,
    ADD COLUMN bank_name VARCHAR(100) NULL,
    ADD COLUMN account_name VARCHAR(150) NULL,
    ADD COLUMN account_number VARCHAR(50) NULL;

UPDATE payment_refund r
JOIN payment_order o ON o.id = r.payment_order_id
SET r.plan_name = o.plan_name
WHERE r.plan_name IS NULL;
