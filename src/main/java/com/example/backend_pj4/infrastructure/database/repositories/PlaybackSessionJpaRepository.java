package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.Instant;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.backend_pj4.infrastructure.database.entities.PlaybackSessionJpaEntity;

public interface PlaybackSessionJpaRepository extends JpaRepository<PlaybackSessionJpaEntity, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from PlaybackSessionJpaEntity s where s.id = :id")
    Optional<PlaybackSessionJpaEntity> findByIdForUpdate(@Param("id") String id);
    long countByCountedAtGreaterThanEqualAndCountedAtLessThan(Instant from, Instant toExclusive);
}
