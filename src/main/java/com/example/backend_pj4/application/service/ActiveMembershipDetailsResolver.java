package com.example.backend_pj4.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.backend_pj4.domain.model.Membership;
import com.example.backend_pj4.domain.repository.MembershipPlanRepository;
import com.example.backend_pj4.domain.repository.MembershipRepository;

@Component
public class ActiveMembershipDetailsResolver {

    private final MembershipRepository membershipRepository;
    private final MembershipPlanRepository membershipPlanRepository;
    private final Clock clock;

    public ActiveMembershipDetailsResolver(MembershipRepository membershipRepository,
                                           MembershipPlanRepository membershipPlanRepository,
                                           Clock clock) {
        this.membershipRepository = membershipRepository;
        this.membershipPlanRepository = membershipPlanRepository;
        this.clock = clock;
    }

    public Map<String, MembershipDetails> resolve(Set<String> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }

        var activeMemberships = membershipRepository.findActiveByUserIds(userIds, LocalDate.now(clock));
        Set<String> planIds = activeMemberships.stream()
                .map(Membership::getMembershipPlanId)
                .filter(planId -> planId != null && !planId.isBlank())
                .collect(Collectors.toSet());
        Map<String, String> planNamesById = membershipPlanRepository.findByIds(planIds).stream()
                .collect(Collectors.toMap(plan -> plan.getId(), plan -> plan.getName()));

        Map<String, MembershipDetails> detailsByUserId = new LinkedHashMap<>();
        for (Membership membership : activeMemberships) {
            detailsByUserId.putIfAbsent(membership.getUserId(), new MembershipDetails(
                    planNamesById.get(membership.getMembershipPlanId()), membership.getEndDate()));
        }
        return Map.copyOf(detailsByUserId);
    }

    public record MembershipDetails(String currentPlanName, LocalDate membershipEndDate) {
    }
}
