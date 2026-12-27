package com.example.backend_pj4.application.usecase.membership;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.port.in.membership.ExpireMembershipsUseCase;
import com.example.backend_pj4.domain.repository.MembershipRepository;

@Service
public class ExpireMembershipsService implements ExpireMembershipsUseCase {
    private final MembershipRepository membershipRepository;

    public ExpireMembershipsService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Override
    @Transactional
    public int execute(LocalDate today) {
        return membershipRepository.expireEndedMemberships(today);
    }
}
