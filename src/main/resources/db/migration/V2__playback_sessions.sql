-- Phục vụ playback tracking và chống tính view ngay khi người dùng chỉ mở phim.
-- ============================================================
-- V2__playback_sessions.sql
-- Playback session dùng để tracking tiến độ và lượt xem hợp lệ
-- ============================================================

CREATE TABLE IF NOT EXISTS `playback_session` (
  `id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  `movie_id` varchar(255) NOT NULL,
  `episode_id` varchar(255) DEFAULT NULL,
  `duration_seconds` int NOT NULL,
  `last_position` int NOT NULL,
  `watched_seconds` bigint NOT NULL,
  `started_at` datetime(6) NOT NULL,
  `last_heartbeat_at` datetime(6) NOT NULL,
  `counted_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_playback_counted_at` (`counted_at`),
  KEY `idx_playback_user_started` (`user_id`, `started_at`),
  CONSTRAINT `fk_playback_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_playback_movie` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`),
  CONSTRAINT `fk_playback_episode` FOREIGN KEY (`episode_id`) REFERENCES `episode` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
