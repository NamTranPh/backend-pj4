package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.backend_pj4.infrastructure.database.entities.MembershipJpaEntity;
import com.example.backend_pj4.common.constants.enums.UserRole;

@Repository
public interface MembershipJpaRepository extends JpaRepository<MembershipJpaEntity, String> {
    @Modifying
    @Query("UPDATE MembershipJpaEntity m SET m.isActive = false WHERE m.isActive = true AND m.endDate < :today")
    int expireEndedMemberships(@Param("today") LocalDate today);

    @Query("SELECT m FROM MembershipJpaEntity m WHERE m.user.id = ?1 AND m.isActive = true AND m.endDate >= ?2")
    Optional<MembershipJpaEntity> findActiveMembershipByUserId(String userId, LocalDate currentDate);

    @Query("SELECT m FROM MembershipJpaEntity m WHERE m.user.id IN :userIds "
            + "AND m.isActive = true AND m.endDate >= :today ORDER BY m.endDate DESC")
    List<MembershipJpaEntity> findActiveMembershipsByUserIds(@Param("userIds") java.util.Set<String> userIds,
                                                              @Param("today") LocalDate today);    
                                                                                                                   
    List<MembershipJpaEntity> findByIsActiveTrueAndPlan_Id(String planId);

    @Query("SELECT COUNT(DISTINCT m.user.id) FROM MembershipJpaEntity m "
            + "WHERE m.isActive = true AND m.endDate >= :today AND m.user.role = :role "
            + "AND m.user.deletedAt IS NULL")
    long countActiveUsersByRole(@Param("role") UserRole role, @Param("today") LocalDate today);
}
