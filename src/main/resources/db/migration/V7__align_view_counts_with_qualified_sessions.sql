CREATE INDEX idx_playback_movie_counted ON playback_session (movie_id, counted_at);

UPDATE movie m
JOIN (
    SELECT movie_id, COUNT(*) AS episode_count
    FROM playback_session
    WHERE counted_at IS NOT NULL AND episode_id IS NOT NULL
    GROUP BY movie_id
) s ON s.movie_id = m.id
SET m.view_count = COALESCE(m.view_count, 0) + s.episode_count;
