package com.example.backend_pj4.domain.repository;

import java.time.Instant;
import java.util.Optional;
import com.example.backend_pj4.domain.model.PlaybackSession;

public interface PlaybackSessionRepository {
    PlaybackSession save(PlaybackSession session);
    Optional<PlaybackSession> findByIdForUpdate(String id);
    long countCountedBetween(Instant from, Instant toExclusive);
}
