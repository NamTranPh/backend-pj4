package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backend_pj4.infrastructure.database.entities.CommentJpaEntity;
public interface CommentJpaRepository
        extends JpaRepository<CommentJpaEntity, String>, JpaSpecificationExecutor<CommentJpaEntity> {
    @Query("SELECT c FROM CommentJpaEntity c WHERE c.rootId IN :rootIds OR c.id IN :rootIds ORDER BY c.createdAt ASC")
    List<CommentJpaEntity> findByRootIds(@Param("rootIds") Collection<String> rootIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE comment SET deleted_at = :now, deleted_by_user_id = :actorId, deletion_root_id = :rootId WHERE id IN (:ids) AND deleted_at IS NULL", nativeQuery = true)
    void softDeleteByIds(@Param("ids") Collection<String> ids, @Param("now") LocalDateTime now,
                         @Param("actorId") String actorId, @Param("rootId") String rootId);

    @Query(value = "SELECT c.* FROM `comment` c JOIN `movie` m ON m.id = c.movie_id LEFT JOIN `user` u ON u.id = c.user_id WHERE c.deleted_at IS NOT NULL AND (:movieId IS NULL OR c.movie_id = :movieId) AND (:q IS NULL OR LOWER(c.content) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(u.name) LIKE LOWER(CONCAT('%', :q, '%')) OR (:movieId IS NULL AND LOWER(m.title) LIKE LOWER(CONCAT('%', :q, '%')))) ORDER BY c.deleted_at DESC, c.id DESC",
            countQuery = "SELECT COUNT(*) FROM `comment` c JOIN `movie` m ON m.id = c.movie_id LEFT JOIN `user` u ON u.id = c.user_id WHERE c.deleted_at IS NOT NULL AND (:movieId IS NULL OR c.movie_id = :movieId) AND (:q IS NULL OR LOWER(c.content) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(u.name) LIKE LOWER(CONCAT('%', :q, '%')) OR (:movieId IS NULL AND LOWER(m.title) LIKE LOWER(CONCAT('%', :q, '%'))))",
            nativeQuery = true)
    org.springframework.data.domain.Page<CommentJpaEntity> findDeletedForAdmin(@Param("movieId") String movieId,
            @Param("q") String query, org.springframework.data.domain.Pageable pageable);

    /** Đường lui khi Redis không ghi được; đường bình thường là {@link #recountLikeCounts}. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE CommentJpaEntity c SET c.likeCount = c.likeCount + :delta WHERE c.id = :id")
    void addLikeCount(@Param("id") String id, @Param("delta") int delta);

    /**
     * Đếm lại từ bảng {@code comment_like} chứ không cộng dồn delta — nhờ vậy số liệu tự chữa
     * lành sau khi Redis restart làm mất phần delta chưa flush.
     *
     * <p>Native query vì JPQL không cho subquery trong mệnh đề SET của câu UPDATE.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE comment c SET c.like_count = "
            + "(SELECT COUNT(*) FROM comment_like cl WHERE cl.comment_id = c.id) "
            + "WHERE c.id IN (:ids)", nativeQuery = true)
    void recountLikeCounts(@Param("ids") Collection<String> ids);

    @Query("SELECT c.movie.id, COUNT(c.id) FROM CommentJpaEntity c WHERE c.movie.id IN :movieIds AND c.isApproved = true GROUP BY c.movie.id")
    List<Object[]> countGroupedByMovieIds(@Param("movieIds") Collection<String> movieIds);
}
