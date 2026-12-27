package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backend_pj4.infrastructure.database.entities.UploadSessionJpaEntity;

public interface UploadSessionJpaRepository extends JpaRepository<UploadSessionJpaEntity, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from UploadSessionJpaEntity e where e.id = :id")
    Optional<UploadSessionJpaEntity> lockById(@Param("id") String id);

    @Query("select s.fileName from UploadSessionJpaEntity s where s.rawFileKey = :key")
    Optional<String> fileNameByRawKey(@Param("key") String key);

    @Query("SELECT s FROM UploadSessionJpaEntity s WHERE s.status = 'ACTIVE' AND s.expiresAt < :now")
    List<UploadSessionJpaEntity> findExpired(@Param("now") LocalDateTime now);
}
