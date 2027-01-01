package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.common.constants.enums.UserRole;
import com.example.backend_pj4.common.constants.enums.AccountStatus;
import com.example.backend_pj4.infrastructure.database.entities.UserJpaEntity;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, String> {
    @Query("select u.id from UserJpaEntity u where u.role = :role and u.accountStatus = :status and u.isBanned = false and u.deletedAt is null")
    java.util.List<String> findActiveIdsByRole(@Param("role") UserRole role, @Param("status") AccountStatus status);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserJpaEntity u where u.id = :id")
    Optional<UserJpaEntity> findByIdForUpdate(@Param("id") String id);

    Optional<UserJpaEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    boolean existsByProfileUrl(String profileUrl);

    /** Tìm người dùng theo email hoặc tên */
    @Query("SELECT u FROM UserJpaEntity u WHERE u.role = :role AND (:search IS NULL OR :search = '' "
            + "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<UserJpaEntity> searchUsers(
            @Param("role") UserRole role,
            @Param("search") String search,
            Pageable pageable);

    long countByRole(UserRole role);

    long countByRoleAndAccountStatus(UserRole role, AccountStatus accountStatus);

    long countByRoleAndIsBannedTrue(UserRole role);

    @Modifying
    @Transactional
    @Query("UPDATE UserJpaEntity u SET u.lastActiveAt = :now WHERE u.email = :email")
    void updateLastActiveAt(@Param("email") String email, @Param("now") LocalDateTime now);
}
