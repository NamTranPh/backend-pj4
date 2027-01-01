package com.example.backend_pj4.application.query.user;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.user.AdminUserStatisticsResult;
import com.example.backend_pj4.application.port.in.user.GetAdminUserStatisticsQuery;
import com.example.backend_pj4.common.constants.enums.AccountStatus;
import com.example.backend_pj4.common.constants.enums.UserRole;
import com.example.backend_pj4.domain.repository.MembershipRepository;
import com.example.backend_pj4.domain.repository.UserRepository;

@Service
public class GetAdminUserStatisticsQueryHandler implements GetAdminUserStatisticsQuery {

    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;

    public GetAdminUserStatisticsQueryHandler(
            UserRepository userRepository,
            MembershipRepository membershipRepository) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserStatisticsResult execute() {
        return new AdminUserStatisticsResult(
                userRepository.countByRole(UserRole.USER),
                userRepository.countByRoleAndAccountStatus(UserRole.USER, AccountStatus.ACTIVE),
                membershipRepository.countActiveUsersByRole(UserRole.USER, LocalDate.now()),
                userRepository.countBannedByRole(UserRole.USER));
    }
}
