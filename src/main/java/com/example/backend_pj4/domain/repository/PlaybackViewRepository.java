package com.example.backend_pj4.domain.repository;

import java.time.Instant;

public interface PlaybackViewRepository {
    boolean recordMovieView(String userId, String movieId, Instant viewedAt);

    boolean recordEpisodeView(String userId, String episodeId, Instant viewedAt);

    long countMovieViewsBetween(Instant from, Instant toExclusive);
}
