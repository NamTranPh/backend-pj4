package com.example.backend_pj4.application.service;

import java.time.Clock;
import java.time.LocalDate;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.constants.enums.UserRole;
import com.example.backend_pj4.common.exceptions.CustomException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.backend_pj4.domain.repository.UserRepository;
import com.example.backend_pj4.domain.repository.MembershipRepository;

@Service
@RequiredArgsConstructor
public class PlaybackAccessPolicy {
    private final UserRepository users;
    private final MembershipRepository memberships;
    private final Clock clock;

    public void check(String userId, boolean premium, boolean preview) {
        if (userId == null || userId.isBlank()) throw new CustomException(ErrorCode.UNAUTHORIZED);
        var user = users.findById(userId)
                .or(() -> preview ? users.findByEmail(userId) : java.util.Optional.empty())
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));
        if (Boolean.TRUE.equals(user.getIsBanned())) throw new CustomException(ErrorCode.ACCOUNT_BANNED);
        if (preview) {
            if (user.getRole() != UserRole.ADMIN) throw new CustomException(ErrorCode.ACCESS_DENIED);
            return;
        }
        if (premium) {
            var membership = memberships.findActiveByUserId(user.getId())
                    .orElseThrow(() -> new CustomException(ErrorCode.MEMBERSHIP_REQUIRED));
            if (!Boolean.TRUE.equals(membership.getIsActive()) || membership.getEndDate() == null
                    || membership.getEndDate().isBefore(LocalDate.now(clock))) {
                throw new CustomException(ErrorCode.MEMBERSHIP_EXPIRED);
            }
        }
    }
}
