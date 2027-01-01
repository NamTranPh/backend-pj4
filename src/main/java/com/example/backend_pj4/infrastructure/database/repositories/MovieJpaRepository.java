package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backend_pj4.common.constants.enums.VideoStatus;
import com.example.backend_pj4.common.constants.enums.VideoVisibility;
import com.example.backend_pj4.domain.model.MovieStatisticsSnapshot;
import com.example.backend_pj4.infrastructure.database.entities.MovieJpaEntity;

/**
 * Lọc và phân trang đến từ {@link JpaSpecificationExecutor} kết hợp
 * {@code MovieSpecification.buildFilter(...)}, nên ở đây không khai báo method
 * tìm kiếm nào.
 */
public interface MovieJpaRepository
                extends JpaRepository<MovieJpaEntity, String>, JpaSpecificationExecutor<MovieJpaEntity> {
    @Query("SELECT new com.example.backend_pj4.domain.model.MovieStatisticsSnapshot("
            + "COUNT(m), "
            + "COALESCE(SUM(CASE WHEN m.status = :ready AND m.visibility = :publicVisibility THEN 1L ELSE 0L END), 0L), "
            + "COALESCE(SUM(CASE WHEN m.status = :processing OR m.status = :failed THEN 1L ELSE 0L END), 0L), "
            + "COALESCE(SUM(m.viewCount), 0L)) "
            + "FROM MovieJpaEntity m WHERE m.deletedAt IS NULL")
    MovieStatisticsSnapshot getAdminStatistics(
            @Param("ready") VideoStatus ready,
            @Param("publicVisibility") VideoVisibility publicVisibility,
            @Param("processing") VideoStatus processing,
            @Param("failed") VideoStatus failed);

    @Modifying
    @Query("update MovieJpaEntity m set m.viewCount = coalesce(m.viewCount, 0) + 1 where m.id = :id and m.deletedAt is null")
    int incrementViewCount(@Param("id") String id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from MovieJpaEntity e where e.id = :id")
    Optional<MovieJpaEntity> lockById(@Param("id") String id);


        Optional<MovieJpaEntity> findBySlug(String slug);

        boolean existsBySlug(String slug);

        boolean existsByPosterUrl(String posterUrl);

        boolean existsByBackdropUrl(String backdropUrl);

        /** Bỏ qua bộ lọc soft-delete của Hibernate, dùng cho luồng khôi phục phim. */
        @Query(value = "SELECT * FROM movie WHERE id = :id", nativeQuery = true)
        Optional<MovieJpaEntity> findByIdIncludingDeleted(@Param("id") String id);

        @Modifying
        @Query(value = "UPDATE episode SET deleted_at = NOW(6), deleted_with_movie = TRUE WHERE movie_id = :movieId AND deleted_at IS NULL", nativeQuery = true)
        void softDeleteEpisodesByMovieId(@Param("movieId") String movieId);

        @Modifying
        @Query(value = "UPDATE episode SET deleted_at = NULL, deleted_with_movie = FALSE WHERE movie_id = :movieId AND deleted_at IS NOT NULL AND deleted_with_movie = TRUE", nativeQuery = true)
        void restoreEpisodesByMovieId(@Param("movieId") String movieId);

        @Query("""
                            SELECT DISTINCT m FROM MovieJpaEntity m
                            JOIN m.genres g
                            WHERE m.id <> :movieId
                              AND m.status = com.example.backend_pj4.common.constants.enums.VideoStatus.READY
                              AND m.visibility = com.example.backend_pj4.common.constants.enums.VideoVisibility.PUBLIC
                              AND g.id IN :genreIds
                            ORDER BY m.rating DESC, m.releaseYear DESC
                        """)
        List<MovieJpaEntity> findRelatedByGenres(
                        @Param("movieId") String movieId,
                        @Param("genreIds") Collection<String> genreIds,
                        Pageable pageable);

        @Query("""
                            SELECT m FROM MovieJpaEntity m
                            WHERE m.id <> :movieId
                              AND m.status = com.example.backend_pj4.common.constants.enums.VideoStatus.READY
                              AND m.visibility = com.example.backend_pj4.common.constants.enums.VideoVisibility.PUBLIC
                            ORDER BY m.rating DESC, m.releaseYear DESC
                        """)
        List<MovieJpaEntity> findTopPublicMovies(
                        @Param("movieId") String movieId,
                        Pageable pageable);

        @Query("""
                            SELECT m FROM MovieJpaEntity m
                            WHERE m.status = :status
                              AND m.visibility = :visibility
                            ORDER BY m.createdAt DESC
                        """)
        List<MovieJpaEntity> findNewestPublic(
                        @Param("status") VideoStatus status,
                        @Param("visibility") VideoVisibility visibility,
                        Pageable pageable);

        @Query("""
                            SELECT m FROM MovieJpaEntity m
                            WHERE m.status = :status
                              AND m.visibility = :visibility
                            ORDER BY m.rating DESC, m.viewCount DESC
                        """)
        List<MovieJpaEntity> findTopRatedPublic(
                        @Param("status") VideoStatus status,
                        @Param("visibility") VideoVisibility visibility,
                        Pageable pageable);

        /**
         * Xếp hạng thịnh hành = rating * ln(viewCount + 1).
         * Dùng native query vì JPQL không sắp xếp ổn định theo một biểu thức toán học
         * có hàm
         */
        @Query(value = """
                            SELECT * FROM movie
                            WHERE deleted_at IS NULL
                              AND status = 'READY'
                              AND visibility = 'PUBLIC'
                              AND (:movieType IS NULL OR movie_type = :movieType)
                            ORDER BY COALESCE(rating, 0) * LN(COALESCE(view_count, 0) + 1) DESC, created_at DESC
                            LIMIT :limit
                        """, nativeQuery = true)
        List<MovieJpaEntity> findTrendingPublic(@Param("limit") int limit, @Param("movieType") String movieType);

        @Query("""
                            SELECT m FROM MovieJpaEntity m
                            WHERE m.status = :status
          AND NOT EXISTS (SELECT p.rawKey FROM VideoPublicationJpaEntity p WHERE p.rawKey = m.rawFileKey)
                              AND (m.updatedAt < :threshold OR (m.updatedAt IS NULL AND m.createdAt < :threshold))
                        """)
        List<MovieJpaEntity> findStuckProcessingMovies(
                        @Param("status") VideoStatus status,
                        @Param("threshold") LocalDateTime threshold);
}
