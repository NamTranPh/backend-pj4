-- V3 changed playback counters to unique user/content counts and V7 added all
-- qualified episode sessions to the parent movie. Reconcile both counters to
-- the approved session-based definition while preserving the pre-session baseline.
UPDATE movie m
JOIN (
    SELECT s.movie_id,
           SUM(CASE WHEN s.episode_id IS NULL THEN 1 ELSE 0 END) AS direct_movie_sessions,
           COUNT(DISTINCT s.user_id) AS unique_movie_viewers
    FROM playback_session s
    WHERE s.counted_at IS NOT NULL
    GROUP BY s.movie_id
) counts ON counts.movie_id = m.id
SET m.view_count = GREATEST(0, COALESCE(m.view_count, 0)
    + counts.direct_movie_sessions - counts.unique_movie_viewers);

UPDATE episode e
JOIN (
    SELECT s.episode_id,
           COUNT(*) AS episode_sessions,
           COUNT(DISTINCT s.user_id) AS unique_episode_viewers
    FROM playback_session s
    WHERE s.counted_at IS NOT NULL AND s.episode_id IS NOT NULL
    GROUP BY s.episode_id
) counts ON counts.episode_id = e.id
SET e.view_count = GREATEST(0, COALESCE(e.view_count, 0)
    + counts.episode_sessions - counts.unique_episode_viewers);
