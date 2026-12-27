package com.example.backend_pj4.infrastructure.database.adapters;

import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import com.example.backend_pj4.domain.model.PlaybackSession;
import com.example.backend_pj4.domain.repository.PlaybackSessionRepository;
import com.example.backend_pj4.infrastructure.database.repositories.PlaybackSessionJpaRepository;
import com.example.backend_pj4.infrastructure.database.mappers.PlaybackSessionPersistenceMapper;

@Repository
@RequiredArgsConstructor
public class JpaPlaybackSessionRepositoryAdapter implements PlaybackSessionRepository {
    private final PlaybackSessionJpaRepository repository;
    private final PlaybackSessionPersistenceMapper mapper;
    public PlaybackSession save(PlaybackSession session) {
        return mapper.toDomain(repository.save(mapper.toEntity(session)));
    }
    public Optional<PlaybackSession> findByIdForUpdate(String id) {
        return repository.findByIdForUpdate(id).map(mapper::toDomain);
    }
    public long countCountedBetween(Instant from, Instant toExclusive) {
        return repository.countByCountedAtGreaterThanEqualAndCountedAtLessThan(from, toExclusive);
    }
}
