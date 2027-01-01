package com.example.backend_pj4.infrastructure.database.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backend_pj4.infrastructure.database.entities.NotificationJpaEntity;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, String> {

    /** Tìm theo tiêu đề/nội dung, kèm lọc đã đọc. Tham số null thì bỏ qua điều kiện đó. */
    @Query("SELECT n FROM NotificationJpaEntity n WHERE n.user.id = :userId "
            + "AND (:search IS NULL OR :search = '' "
            + "     OR LOWER(n.title) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "     OR LOWER(n.content) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND n.deletedAt IS NULL AND (:isRead IS NULL OR n.isRead = :isRead)")
    Page<NotificationJpaEntity> search(@Param("userId") String userId,
                                       @Param("search") String search,
                                       @Param("isRead") Boolean isRead,
                                       Pageable pageable);

    long countByUser_IdAndIsReadFalseAndDeletedAtIsNull(String userId);

    @Modifying
    @Query("UPDATE NotificationJpaEntity n SET n.isRead = :isRead, n.readAt = CASE WHEN :isRead = true THEN CURRENT_TIMESTAMP ELSE NULL END WHERE n.id = :id AND n.user.id = :userId AND n.deletedAt IS NULL")
    void setReadState(@Param("id") String id, @Param("userId") String userId,
                      @Param("isRead") boolean isRead);

    @Modifying
    @Query("UPDATE NotificationJpaEntity n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP WHERE n.user.id = :userId AND n.isRead = false AND n.deletedAt IS NULL")
    void markAllAsRead(@Param("userId") String userId);

    @Modifying
    @Query("UPDATE NotificationJpaEntity n SET n.deletedAt = CURRENT_TIMESTAMP WHERE n.id = :id AND n.user.id = :userId AND n.deletedAt IS NULL")
    void softDelete(@Param("id") String id, @Param("userId") String userId);
}
