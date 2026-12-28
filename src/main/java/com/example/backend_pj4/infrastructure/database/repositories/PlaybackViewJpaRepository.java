package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backend_pj4.infrastructure.database.entities.PlaybackViewJpaEntity;

public interface PlaybackViewJpaRepository extends JpaRepository<PlaybackViewJpaEntity, String> {

    @Modifying
    @Query(value = "INSERT IGNORE INTO playback_view (id, user_id, content_type, content_id, viewed_at) "
            + "VALUES (:id, :userId, :contentType, :contentId, :viewedAt)", nativeQuery = true)
    int insertIfAbsent(@Param("id") String id,
                       @Param("userId") String userId,
                       @Param("contentType") String contentType,
                       @Param("contentId") String contentId,
                       @Param("viewedAt") Instant viewedAt);

    @Modifying
    @Query(value = "INSERT IGNORE INTO playback_view (id, user_id, content_type, content_id, viewed_at) "
            + "SELECT UUID(), user_id, 'MOVIE', movie_id, MIN(counted_at) FROM playback_session "
            + "WHERE counted_at IS NOT NULL GROUP BY user_id, movie_id", nativeQuery = true)
    int backfillMovieViewsFromCountedSessions();

    @Modifying
    @Query(value = "INSERT IGNORE INTO playback_view (id, user_id, content_type, content_id, viewed_at) "
            + "SELECT UUID(), user_id, 'EPISODE', episode_id, MIN(counted_at) FROM playback_session "
            + "WHERE counted_at IS NOT NULL AND episode_id IS NOT NULL GROUP BY user_id, episode_id", nativeQuery = true)
    int backfillEpisodeViewsFromCountedSessions();

    @Modifying
    @Query(value = "UPDATE movie m LEFT JOIN (SELECT movie_id, COUNT(*) AS session_count, "
            + "COUNT(DISTINCT user_id) AS unique_user_count FROM playback_session "
            + "WHERE counted_at IS NOT NULL GROUP BY movie_id) s ON s.movie_id = m.id "
            + "SET m.view_count = GREATEST(0, COALESCE(m.view_count, 0) "
            + "- COALESCE(s.session_count, 0) + COALESCE(s.unique_user_count, 0))", nativeQuery = true)
    int deduplicateLegacyMovieViewCounts();

    @Modifying
    @Query(value = "UPDATE episode e LEFT JOIN (SELECT episode_id, COUNT(*) AS session_count, "
            + "COUNT(DISTINCT user_id) AS unique_user_count FROM playback_session "
            + "WHERE counted_at IS NOT NULL AND episode_id IS NOT NULL GROUP BY episode_id) s ON s.episode_id = e.id "
            + "SET e.view_count = GREATEST(0, COALESCE(e.view_count, 0) "
            + "- COALESCE(s.session_count, 0) + COALESCE(s.unique_user_count, 0))", nativeQuery = true)
    int deduplicateLegacyEpisodeViewCounts();

    long countByContentTypeAndViewedAtGreaterThanEqualAndViewedAtLessThan(
            String contentType, Instant from, Instant toExclusive);
}
