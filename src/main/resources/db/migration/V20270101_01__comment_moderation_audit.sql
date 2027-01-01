ALTER TABLE `comment`
  ADD COLUMN `deleted_by_user_id` varchar(36) NULL,
  ADD COLUMN `deletion_root_id` varchar(255) NULL,
  ADD COLUMN `moderation_reason` text NULL;

CREATE INDEX `idx_comment_deletion_root_id` ON `comment` (`deletion_root_id`);
