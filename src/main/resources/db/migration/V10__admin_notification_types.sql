ALTER TABLE `notification`
  MODIFY COLUMN `reference_type` enum('COMMENT','EPISODE','MEMBERSHIP','MOVIE','REPORT','PAYMENT_REFUND') DEFAULT NULL,
  MODIFY COLUMN `type` enum('COMMENT_REPLY','MEMBERSHIP_EXPIRY','NEW_EPISODE','NEW_REPORT','REPORT_RESOLVED','SYSTEM','NEW_REFUND_REQUEST','VIDEO_PROCESSING_FAILED') NOT NULL;

CREATE INDEX `idx_notification_user_deleted_created` ON `notification` (`user_id`, `deleted_at`, `created_at`);
