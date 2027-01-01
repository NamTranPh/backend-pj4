-- Một lượt cấp phim cho mỗi user/phim; với series, thêm một lượt cấp tập cho mỗi user/tập.
CREATE TABLE IF NOT EXISTS `playback_view` (
  `id` varchar(36) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  `content_type` varchar(20) NOT NULL,
  `content_id` varchar(255) NOT NULL,
  `viewed_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_playback_view_user_content` (`user_id`, `content_type`, `content_id`),
  KEY `idx_playback_view_type_viewed` (`content_type`, `viewed_at`),
  CONSTRAINT `fk_playback_view_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Nạp lịch sử đã được tính trước migration, khử trùng theo user và nội dung.
INSERT IGNORE INTO `playback_view` (`id`, `user_id`, `content_type`, `content_id`, `viewed_at`)
SELECT UUID(), `user_id`, 'MOVIE', `movie_id`, MIN(`counted_at`)
FROM `playback_session`
WHERE `counted_at` IS NOT NULL
GROUP BY `user_id`, `movie_id`;

INSERT IGNORE INTO `playback_view` (`id`, `user_id`, `content_type`, `content_id`, `viewed_at`)
SELECT UUID(), `user_id`, 'EPISODE', `episode_id`, MIN(`counted_at`)
FROM `playback_session`
WHERE `counted_at` IS NOT NULL AND `episode_id` IS NOT NULL
GROUP BY `user_id`, `episode_id`;

-- Giữ nguyên phần view_count có trước playback_session và thay phần session lặp bằng lượt unique.
UPDATE `movie` m
LEFT JOIN (
  SELECT `movie_id`, COUNT(*) AS `session_count`, COUNT(DISTINCT `user_id`) AS `unique_user_count`
  FROM `playback_session`
  WHERE `counted_at` IS NOT NULL
  GROUP BY `movie_id`
) s ON s.`movie_id` = m.`id`
SET m.`view_count` = GREATEST(0, COALESCE(m.`view_count`, 0)
  - COALESCE(s.`session_count`, 0) + COALESCE(s.`unique_user_count`, 0));

UPDATE `episode` e
LEFT JOIN (
  SELECT `episode_id`, COUNT(*) AS `session_count`, COUNT(DISTINCT `user_id`) AS `unique_user_count`
  FROM `playback_session`
  WHERE `counted_at` IS NOT NULL AND `episode_id` IS NOT NULL
  GROUP BY `episode_id`
) s ON s.`episode_id` = e.`id`
SET e.`view_count` = GREATEST(0, COALESCE(e.`view_count`, 0)
  - COALESCE(s.`session_count`, 0) + COALESCE(s.`unique_user_count`, 0));
