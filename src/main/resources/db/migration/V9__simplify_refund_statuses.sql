-- The approved refund flow has one active state and two final states.
-- Preserve legacy rows while mapping them to the closest supported state.
UPDATE payment_refund
SET status = 'REQUESTED'
WHERE status = 'PROCESSING';

UPDATE payment_refund
SET status = 'REJECTED'
WHERE status = 'CANCELLED';

ALTER TABLE payment_refund
    MODIFY COLUMN status ENUM('COMPLETED', 'REJECTED', 'REQUESTED') NOT NULL;
