package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backend_pj4.common.constants.enums.VideoStatus;
import com.example.backend_pj4.infrastructure.database.entities.EpisodeJpaEntity;

public interface EpisodeJpaRepository extends JpaRepository<EpisodeJpaEntity, String> {
    @org.springframework.data.jpa.repository.Modifying
    @Query("update EpisodeJpaEntity e set e.viewCount = coalesce(e.viewCount, 0) + 1 where e.id = :id and e.deletedAt is null")
    int incrementViewCount(@Param("id") String id);
    @org.springframework.data.jpa.repository.Modifying
    @Query(value = "UPDATE episode SET deleted_at = NOW(6), deleted_with_movie = FALSE WHERE id = :id AND movie_id = :movieId AND deleted_at IS NULL", nativeQuery = true)
    int softDeleteByIdAndMovieId(@Param("id") String id, @Param("movieId") String movieId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EpisodeJpaEntity e where e.id = :id")
    Optional<EpisodeJpaEntity> lockById(@Param("id") String id);


    /** Tập của một phim, tìm theo tiêu đề. Search rỗng thì trả tất cả. */
    @Query("SELECT e FROM EpisodeJpaEntity e WHERE e.movie.id = :movieId "
            + "AND (:search IS NULL OR :search = '' "
            + "     OR LOWER(e.title) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<EpisodeJpaEntity> searchByMovieId(@Param("movieId") String movieId,
                                           @Param("search") String search,
                                           Pageable pageable);
    List<EpisodeJpaEntity> findByMovie_Id(String movieId);
    Optional<EpisodeJpaEntity> findByMovie_IdAndEpisodeNumber(String movieId, Integer episodeNumber);
    List<EpisodeJpaEntity> findByMovie_IdOrderByEpisodeNumberAsc(String movieId);
    List<EpisodeJpaEntity> findByStatus(VideoStatus status);
    boolean existsByThumbnailUrl(String thumbnailUrl);
    long countByMovie_Id(String movieId);
    long countByMovie_IdAndStatus(String movieId, VideoStatus status);

    @Query("""
        SELECT e FROM EpisodeJpaEntity e
        WHERE e.status = :status
          AND NOT EXISTS (SELECT p.rawKey FROM VideoPublicationJpaEntity p WHERE p.rawKey = e.rawFileKey)
          AND (e.updatedAt < :threshold OR (e.updatedAt IS NULL AND e.createdAt < :threshold))
    """)
    List<EpisodeJpaEntity> findStuckProcessingEpisodes(
            @Param("status") VideoStatus status,
            @Param("threshold") LocalDateTime threshold
    );
}
