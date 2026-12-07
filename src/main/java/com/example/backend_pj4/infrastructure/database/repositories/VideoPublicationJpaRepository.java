package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.domain.model.VideoPublication.State;
import com.example.backend_pj4.infrastructure.database.entities.VideoPublicationJpaEntity;

public interface VideoPublicationJpaRepository extends JpaRepository<VideoPublicationJpaEntity, String> {
    @Query("select p from VideoPublicationJpaEntity p where p.state = :queued or "
            + "(p.state = :running and p.leaseUntil < :now) order by p.rawKey")
    List<VideoPublicationJpaEntity> claimable(State queued, State running, LocalDateTime now, Pageable page);

    @Transactional
    @Modifying
    @Query("update VideoPublicationJpaEntity p set p.leaseUntil = :until where p.rawKey = :key "
            + "and p.attempt = :attempt and p.state = :running")
    void renew(String key, String attempt, State running, LocalDateTime until);
}
