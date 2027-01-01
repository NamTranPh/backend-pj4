package com.example.backend_pj4.domain.repository;

import java.util.Optional;
import java.util.Set;
import java.time.LocalDate;

import com.example.backend_pj4.domain.model.Membership;
import com.example.backend_pj4.common.constants.enums.UserRole;
public interface MembershipRepository {
    int expireEndedMemberships(LocalDate today);
    Membership save(Membership membership);

    Optional<Membership> findById(String memberId);

    Optional<Membership> findActiveByUserId(String userId);

    java.util.List<Membership> findActiveByUserIds(Set<String> userIds, LocalDate today);

    java.util.List<Membership> findActiveByPlanId(String planId);
    long countActiveUsersByRole(UserRole role, LocalDate today);
    
    void deleteById(String memberId);
}
