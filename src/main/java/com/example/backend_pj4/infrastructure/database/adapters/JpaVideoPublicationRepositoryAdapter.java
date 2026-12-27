package com.example.backend_pj4.infrastructure.database.adapters;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;

import com.example.backend_pj4.domain.model.VideoPublication;
import com.example.backend_pj4.domain.model.VideoPublication.State;
import com.example.backend_pj4.domain.repository.VideoPublicationRepository;
import com.example.backend_pj4.infrastructure.database.entities.VideoPublicationJpaEntity;
import com.example.backend_pj4.infrastructure.database.repositories.VideoPublicationJpaRepository;

@Repository
@RequiredArgsConstructor
public class JpaVideoPublicationRepositoryAdapter implements VideoPublicationRepository {
    private final VideoPublicationJpaRepository repository;

    public Optional<VideoPublication> find(String rawKey) {
        return repository.findById(rawKey).map(this::toDomain);
    }

    public void save(VideoPublication p) {
        repository.save(new VideoPublicationJpaEntity(p.rawKey(), p.contentId(), p.episode(), p.state(),
                p.attempt(), p.leaseUntil()));
    }

    public List<VideoPublication> claimable(LocalDateTime now, int limit) {
        return repository.claimable(State.QUEUED, State.RUNNING, now, PageRequest.of(0, limit))
                .stream().map(this::toDomain).toList();
    }

    public void renew(String rawKey, String attempt, LocalDateTime until) {
        repository.renew(rawKey, attempt, State.RUNNING, until);
    }

    private VideoPublication toDomain(VideoPublicationJpaEntity e) {
        return new VideoPublication(e.getRawKey(), e.getContentId(), e.isEpisode(), e.getState(),
                e.getAttempt(), e.getLeaseUntil());
    }
}
