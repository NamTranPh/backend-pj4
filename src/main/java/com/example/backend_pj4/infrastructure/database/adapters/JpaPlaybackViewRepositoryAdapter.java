package com.example.backend_pj4.infrastructure.database.adapters;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.example.backend_pj4.domain.repository.PlaybackViewRepository;
import com.example.backend_pj4.infrastructure.database.repositories.PlaybackViewJpaRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JpaPlaybackViewRepositoryAdapter implements PlaybackViewRepository {

    private static final String MOVIE = "MOVIE";
    private static final String EPISODE = "EPISODE";

    private final PlaybackViewJpaRepository repository;

    @Override
    public boolean recordMovieView(String userId, String movieId, Instant viewedAt) {
        return repository.insertIfAbsent(UUID.randomUUID().toString(), userId, MOVIE, movieId, viewedAt) == 1;
    }

    @Override
    public boolean recordEpisodeView(String userId, String episodeId, Instant viewedAt) {
        return repository.insertIfAbsent(UUID.randomUUID().toString(), userId, EPISODE, episodeId, viewedAt) == 1;
    }

    @Override
    public long countMovieViewsBetween(Instant from, Instant toExclusive) {
        return repository.countByContentTypeAndViewedAtGreaterThanEqualAndViewedAtLessThan(MOVIE, from, toExclusive);
    }
}
