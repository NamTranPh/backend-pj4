package com.example.backend_pj4.application.usecase.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.user.UserProfileResult;
import com.example.backend_pj4.application.mapper.UserResultMapper;
import com.example.backend_pj4.application.port.in.user.GetUserByIdUseCase;
import com.example.backend_pj4.application.service.ActiveMembershipDetailsResolver;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.UserRepository;

@Service
public class GetUserByIdService implements GetUserByIdUseCase {

    private final UserRepository userRepository;
    private final UserResultMapper userResultMapper;
    private final ActiveMembershipDetailsResolver membershipDetailsResolver;

    public GetUserByIdService(UserRepository userRepository, UserResultMapper userResultMapper,
                              ActiveMembershipDetailsResolver membershipDetailsResolver) {
        this.userRepository = userRepository;
        this.userResultMapper = userResultMapper;
        this.membershipDetailsResolver = membershipDetailsResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResult execute(String userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        var membership = membershipDetailsResolver.resolve(java.util.Set.of(userId)).get(userId);
        return userResultMapper.toResult(user, membership != null,
                membership == null ? null : membership.currentPlanName(),
                membership == null ? null : membership.membershipEndDate());
    }
}
