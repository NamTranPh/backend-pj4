ALTER TABLE `episode`
  DROP INDEX `UK5epowkwep8ibm977ebqjf2l5k`,
  ADD COLUMN `deleted_with_movie` bit(1) NOT NULL DEFAULT b'0',
  ADD COLUMN `active_episode_number` int
    GENERATED ALWAYS AS (
      CASE WHEN `deleted_at` IS NULL THEN `episode_number` ELSE NULL END
    ) STORED,
  ADD UNIQUE KEY `uk_episode_movie_active_number` (`movie_id`, `active_episode_number`);
