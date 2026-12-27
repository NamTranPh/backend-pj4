-- ============================================================
-- V1__create_all_tables.sql
-- Flyway baseline: toàn bộ 24 bảng của movie_db
-- Quy ước tương lai: V2__..., V3__... cho mỗi thay đổi schema
-- ============================================================


CREATE TABLE IF NOT EXISTS `actor` (
  `id` varchar(255) NOT NULL,
  `avatar_url` varchar(500) DEFAULT NULL,
  `bio` text,
  `birth_date` date DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `nationality` varchar(100) DEFAULT NULL,
  `original_name` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_actor_deleted_at` (`deleted_at`),
  KEY `idx_actor_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `genre` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `description` text,
  `icon` varchar(255) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `slug` varchar(120) NOT NULL,
  `status` enum('ACTIVE','INACTIVE') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKctffrbu4484ft8dlsa5vmqdka` (`name`),
  UNIQUE KEY `UKne8gkmt94qta27f5x4nctur45` (`slug`),
  KEY `idx_genre_deleted_at` (`deleted_at`),
  KEY `idx_genre_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `membership_plan` (
  `id` varchar(255) NOT NULL,
  `can_download` bit(1) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` text,
  `duration_days` int NOT NULL,
  `is_active` bit(1) DEFAULT NULL,
  `max_devices` int DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `slug` varchar(150) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `video_quality` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK9esh4hi7u5ragkab4ypn32u8j` (`name`),
  UNIQUE KEY `UKcx48o5jjbo6xkfsyrimqauv66` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `otp_verification` (
  `id` varchar(255) NOT NULL,
  `code_hash` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `type` enum('PASSWORD_RESET','REGISTRATION') NOT NULL,
  `used_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_otp_email` (`email`),
  KEY `idx_otp_expires_at` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `outbox_event` (
  `id` varchar(255) NOT NULL,
  `aggregate_id` varchar(36) NOT NULL,
  `aggregate_type` varchar(50) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `event_data` json NOT NULL,
  `event_type` varchar(100) NOT NULL,
  `processed` bit(1) DEFAULT NULL,
  `processed_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_outbox_event_aggregate_id` (`aggregate_id`),
  KEY `idx_outbox_event_event_type` (`event_type`),
  KEY `idx_outbox_event_processed` (`processed`),
  KEY `idx_outbox_event_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `refresh_token` (
  `id` varchar(255) NOT NULL,
  `is_admin` bit(1) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `expires_at` datetime(6) NOT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `last_used_at` datetime(6) DEFAULT NULL,
  `revoked_at` datetime(6) DEFAULT NULL,
  `session_id` varchar(36) DEFAULT NULL,
  `token_id` varchar(255) NOT NULL,
  `user_agent` varchar(512) DEFAULT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_refresh_token_token_id` (`token_id`),
  KEY `idx_refresh_token_user_id` (`user_id`),
  KEY `idx_refresh_token_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `upload_session` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `expires_at` datetime(6) NOT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_size_bytes` bigint NOT NULL,
  `raw_file_key` varchar(500) NOT NULL,
  `status` varchar(20) NOT NULL,
  `target_id` varchar(36) NOT NULL,
  `target_type` varchar(20) NOT NULL,
  `upload_id` varchar(512) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_upload_session_target` (`target_id`,`target_type`),
  KEY `idx_upload_session_status_expires` (`status`,`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `user` (
  `id` varchar(255) NOT NULL,
  `account_status` enum('ACTIVE','INACTIVE') DEFAULT NULL,
  `address` text,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `email_verified` bit(1) DEFAULT NULL,
  `failed_login_attempts` int DEFAULT NULL,
  `first_failure_at` datetime(6) DEFAULT NULL,
  `is_banned` bit(1) NOT NULL,
  `last_active_at` datetime(6) DEFAULT NULL,
  `locked_until` datetime(6) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `profile_url` varchar(500) DEFAULT NULL,
  `role` enum('ADMIN','USER') NOT NULL,
  `token_version` int NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKob8kqyqqgmefl0aco34akdtpe` (`email`),
  UNIQUE KEY `UK589idila9li6a4arw1t8ht1gx` (`phone`),
  KEY `idx_user_account_status` (`account_status`),
  KEY `idx_user_deleted_at` (`deleted_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `video_publication` (
  `raw_key` varchar(500) NOT NULL,
  `attempt` varchar(36) DEFAULT NULL,
  `content_id` varchar(36) NOT NULL,
  `episode` bit(1) NOT NULL,
  `lease_until` datetime(6) DEFAULT NULL,
  `state` enum('FAILED','PUBLISHED','QUEUED','RUNNING','STAGED') NOT NULL,
  PRIMARY KEY (`raw_key`),
  KEY `idx_video_publication_queue` (`state`,`lease_until`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `upload_part` (
  `id` varchar(255) NOT NULL,
  `etag` varchar(255) NOT NULL,
  `part_number` int NOT NULL,
  `size_bytes` bigint NOT NULL,
  `uploaded_at` datetime(6) DEFAULT NULL,
  `session_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKlvpf3f37cs8w5lh2nt7vkvkv9` (`session_id`,`part_number`),
  CONSTRAINT `FKybgedbsxvt35dfi5rqjybret` FOREIGN KEY (`session_id`) REFERENCES `upload_session` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `membership` (
  `id` varchar(255) NOT NULL,
  `auto_renewal` bit(1) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `end_date` date NOT NULL,
  `is_active` bit(1) DEFAULT NULL,
  `payment_status` enum('FAILED','PAID','PENDING','REFUNDED') DEFAULT NULL,
  `start_date` date NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `membership_plan_id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_membership_user_id` (`user_id`),
  KEY `idx_membership_end_date` (`end_date`),
  KEY `idx_membership_deleted_at` (`deleted_at`),
  KEY `FKrqdaiu9g6ixtqwl0x7uw0rfbn` (`membership_plan_id`),
  CONSTRAINT `FKjp7ht675da9n751xycuwii77s` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FKrqdaiu9g6ixtqwl0x7uw0rfbn` FOREIGN KEY (`membership_plan_id`) REFERENCES `membership_plan` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `movie` (
  `id` varchar(255) NOT NULL,
  `age_rating` enum('C','K','P','T13','T16','T18') NOT NULL,
  `audio_tracks` varchar(255) NOT NULL,
  `backdrop_url` varchar(500) DEFAULT NULL,
  `country` varchar(100) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `description` text,
  `director` varchar(255) DEFAULT NULL,
  `duration` int DEFAULT NULL,
  `is_featured` bit(1) DEFAULT NULL,
  `is_premium` bit(1) DEFAULT NULL,
  `language` varchar(50) DEFAULT NULL,
  `master_playlist_key` varchar(500) DEFAULT NULL,
  `movie_type` enum('SERIES','SINGLE') NOT NULL,
  `original_title` varchar(255) DEFAULT NULL,
  `poster_url` varchar(500) DEFAULT NULL,
  `rating` decimal(3,1) DEFAULT NULL,
  `raw_file_key` varchar(500) DEFAULT NULL,
  `release_year` year DEFAULT NULL,
  `resolutions` json DEFAULT NULL,
  `slug` varchar(255) NOT NULL,
  `status` enum('BANNED','DRAFT','FAILED','PROCESSING','PUBLISHED','READY','REJECTED') NOT NULL,
  `title` varchar(255) NOT NULL,
  `total_episodes` int DEFAULT NULL,
  `trailer_url` varchar(500) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `video_qualities` varchar(255) NOT NULL,
  `view_count` bigint DEFAULT NULL,
  `visibility` enum('MEMBERS_ONLY','PRIVATE','PUBLIC') NOT NULL,
  `created_by` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_movie_slug` (`slug`),
  KEY `idx_movie_movie_type` (`movie_type`),
  KEY `idx_movie_release_year` (`release_year`),
  KEY `idx_movie_rating` (`rating`),
  KEY `idx_movie_status` (`status`),
  KEY `idx_movie_deleted_at` (`deleted_at`),
  KEY `FKjxx409kr79vxtep4t8pcspjh9` (`created_by`),
  CONSTRAINT `FKjxx409kr79vxtep4t8pcspjh9` FOREIGN KEY (`created_by`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `notification` (
  `id` varchar(255) NOT NULL,
  `content` text,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `is_read` bit(1) DEFAULT NULL,
  `read_at` datetime(6) DEFAULT NULL,
  `reference_id` varchar(36) DEFAULT NULL,
  `reference_type` enum('COMMENT','EPISODE','MEMBERSHIP','MOVIE','REPORT') DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `type` enum('COMMENT_REPLY','MEMBERSHIP_EXPIRY','NEW_EPISODE','NEW_REPORT','REPORT_RESOLVED','SYSTEM') NOT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_notification_user_id` (`user_id`),
  KEY `idx_notification_type` (`type`),
  KEY `idx_notification_created_at` (`created_at`),
  KEY `idx_notification_deleted_at` (`deleted_at`),
  CONSTRAINT `FKb0yvoep4h4k92ipon31wmdf7e` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `payment_order` (
  `id` varchar(255) NOT NULL,
  `cancelled_at` datetime(6) DEFAULT NULL,
  `checkout_url` varchar(500) DEFAULT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `duration_days` int NOT NULL,
  `failed_at` datetime(6) DEFAULT NULL,
  `failure_reason` text,
  `gateway` varchar(50) NOT NULL,
  `gateway_transaction_id` varchar(255) DEFAULT NULL,
  `metadata` json DEFAULT NULL,
  `plan_name` varchar(100) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `requested_at` datetime(6) DEFAULT NULL,
  `status` enum('CANCELLED','COMPLETED','FAILED','PENDING') NOT NULL,
  `transaction_code` varchar(100) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `membership_plan_id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  `refunded_amount` decimal(10,2) DEFAULT NULL,
  `refunded_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK8h5kv67aeqnwj3j9u1ef6a03d` (`transaction_code`),
  KEY `idx_payment_order_user_id` (`user_id`),
  KEY `idx_payment_order_status` (`status`),
  KEY `idx_payment_order_transaction_code` (`transaction_code`),
  KEY `FKhpshbfhr40bciwt9hhbfk3tp8` (`membership_plan_id`),
  CONSTRAINT `FKdkj084gg4ak2uy5183lo7qu3q` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FKhpshbfhr40bciwt9hhbfk3tp8` FOREIGN KEY (`membership_plan_id`) REFERENCES `membership_plan` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `report` (
  `id` varchar(255) NOT NULL,
  `admin_note` text,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `description` text,
  `reason` enum('BROKEN_CONTENT','COPYRIGHT','INAPPROPRIATE','OTHER','SPAM') NOT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `status` enum('PENDING','REJECTED','RESOLVED','REVIEWING') DEFAULT NULL,
  `target_id` varchar(36) NOT NULL,
  `target_type` enum('COMMENT','MOVIE','USER') NOT NULL,
  `reporter_id` varchar(255) NOT NULL,
  `resolved_by` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_report_reporter_id` (`reporter_id`),
  KEY `idx_report_target_type` (`target_type`),
  KEY `idx_report_status` (`status`),
  KEY `idx_report_deleted_at` (`deleted_at`),
  KEY `FK4fjimr6vot4salnbn5gxvulfo` (`resolved_by`),
  CONSTRAINT `FK4fjimr6vot4salnbn5gxvulfo` FOREIGN KEY (`resolved_by`) REFERENCES `user` (`id`),
  CONSTRAINT `FKndpjl61ubcm2tkf7ml1ynq13t` FOREIGN KEY (`reporter_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `episode` (
  `id` varchar(255) NOT NULL,
  `air_date` date DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `description` text,
  `duration` int DEFAULT NULL,
  `episode_number` int NOT NULL,
  `is_premium` bit(1) DEFAULT NULL,
  `master_playlist_key` varchar(500) DEFAULT NULL,
  `raw_file_key` varchar(500) DEFAULT NULL,
  `resolutions` json DEFAULT NULL,
  `status` enum('BANNED','DRAFT','FAILED','PROCESSING','PUBLISHED','READY','REJECTED') NOT NULL,
  `thumbnail_url` varchar(500) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `view_count` bigint DEFAULT NULL,
  `movie_id` varchar(255) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK5epowkwep8ibm977ebqjf2l5k` (`movie_id`,`episode_number`),
  KEY `idx_episode_episode_number` (`episode_number`),
  KEY `idx_episode_status` (`status`),
  KEY `idx_episode_deleted_at` (`deleted_at`),
  CONSTRAINT `FKsbpb6q6d7t2jvwfwmlp0953e4` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `list_favorite` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `movie_id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKhkgm0y13d6b330lyha5e7dp1d` (`user_id`,`movie_id`),
  KEY `idx_list_favorite_user_id` (`user_id`),
  KEY `FKl8kudpjbaci5bu7dc5gu8vcl5` (`movie_id`),
  CONSTRAINT `FKl8kudpjbaci5bu7dc5gu8vcl5` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`),
  CONSTRAINT `FKl8xjur8pc6eyqgr8u5cc5051g` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `movie_actor` (
  `id` varchar(255) NOT NULL,
  `character_name` varchar(255) DEFAULT NULL,
  `order_index` int DEFAULT NULL,
  `actor_id` varchar(255) NOT NULL,
  `movie_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_movie_actor` (`movie_id`,`actor_id`),
  KEY `idx_movie_actor_movie` (`movie_id`),
  KEY `idx_movie_actor_actor` (`actor_id`),
  CONSTRAINT `FK69qnqd5hnjn2aykvxcj72r9i5` FOREIGN KEY (`actor_id`) REFERENCES `actor` (`id`),
  CONSTRAINT `FKhedvt8u16luotgyoel4fqy7t1` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `movie_genre` (
  `movie_id` varchar(255) NOT NULL,
  `genre_id` varchar(255) NOT NULL,
  KEY `FK86p3roa187k12avqfl28klp1q` (`genre_id`),
  KEY `FKp6vjabv2e2435at1hnuxg64yv` (`movie_id`),
  CONSTRAINT `FK86p3roa187k12avqfl28klp1q` FOREIGN KEY (`genre_id`) REFERENCES `genre` (`id`),
  CONSTRAINT `FKp6vjabv2e2435at1hnuxg64yv` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `rating` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `review` text,
  `score` int NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `movie_id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKbk5ivl8ny6nmtrmyv9xarg7m1` (`user_id`,`movie_id`),
  KEY `idx_rating_movie_id` (`movie_id`),
  KEY `idx_rating_score` (`score`),
  CONSTRAINT `FKlqsvmdlh3ep1boo7in23xe86y` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`),
  CONSTRAINT `FKpn05vbx6usw0c65tcyuce4dw5` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `payment_refund` (
  `id` varchar(255) NOT NULL,
  `admin_note` text,
  `amount` decimal(10,2) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `processed_at` datetime(6) DEFAULT NULL,
  `processed_by` varchar(36) DEFAULT NULL,
  `reason` text NOT NULL,
  `refund_transaction_code` varchar(100) DEFAULT NULL,
  `requested_at` datetime(6) NOT NULL,
  `status` enum('CANCELLED','COMPLETED','PROCESSING','REJECTED','REQUESTED') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `payment_order_id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_payment_refund_payment_order_id` (`payment_order_id`),
  KEY `idx_payment_refund_user_id` (`user_id`),
  KEY `idx_payment_refund_status` (`status`),
  CONSTRAINT `FKop6hkw552bf1j6smgoqcrq6ow` FOREIGN KEY (`payment_order_id`) REFERENCES `payment_order` (`id`),
  CONSTRAINT `FKt4kviti7kajkbq723bxjlmqcx` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `comment` (
  `id` varchar(255) NOT NULL,
  `content` text NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `is_approved` bit(1) DEFAULT NULL,
  `like_count` int DEFAULT NULL,
  `root_id` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `episode_id` varchar(255) DEFAULT NULL,
  `movie_id` varchar(255) NOT NULL,
  `parent_id` varchar(255) DEFAULT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_comment_user_id` (`user_id`),
  KEY `idx_comment_movie_id` (`movie_id`),
  KEY `idx_comment_episode_id` (`episode_id`),
  KEY `idx_comment_deleted_at` (`deleted_at`),
  KEY `idx_comment_root_id` (`root_id`),
  KEY `idx_comment_movie_created` (`movie_id`,`created_at`),
  KEY `idx_comment_movie_like` (`movie_id`,`like_count`),
  KEY `FKde3rfu96lep00br5ov0mdieyt` (`parent_id`),
  CONSTRAINT `FK8crmm7n5uxkmbgmnbgnamisc8` FOREIGN KEY (`episode_id`) REFERENCES `episode` (`id`),
  CONSTRAINT `FK8kcum44fvpupyw6f5baccx25c` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FKde3rfu96lep00br5ov0mdieyt` FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`),
  CONSTRAINT `FKj6owqni09n6r5rspfx1xtfu23` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `history_watching` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `is_completed` bit(1) DEFAULT NULL,
  `last_position` int DEFAULT NULL,
  `progress` decimal(5,2) DEFAULT NULL,
  `total_duration` int DEFAULT NULL,
  `watch_duration` int DEFAULT NULL,
  `watched_at` datetime(6) DEFAULT NULL,
  `episode_id` varchar(255) DEFAULT NULL,
  `movie_id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_history_watching_user_id` (`user_id`),
  KEY `idx_history_watching_watched_at` (`watched_at`),
  KEY `FKrr7rte33vcbkm8c92xgqgsl6i` (`episode_id`),
  KEY `FK8korndlvkv7kabemu89bfkrn4` (`movie_id`),
  CONSTRAINT `FK8korndlvkv7kabemu89bfkrn4` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`),
  CONSTRAINT `FKma48gfxxb2puvcnju6v9pjc30` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FKrr7rte33vcbkm8c92xgqgsl6i` FOREIGN KEY (`episode_id`) REFERENCES `episode` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `comment_like` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `comment_id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_comment_like_user_comment` (`user_id`,`comment_id`),
  KEY `idx_comment_like_comment_id` (`comment_id`),
  KEY `idx_comment_like_user_id` (`user_id`),
  CONSTRAINT `FK6arwb0j7by23pw04ljdtxq4p5` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FKqlv8phl1ibeh0efv4dbn3720p` FOREIGN KEY (`comment_id`) REFERENCES `comment` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
