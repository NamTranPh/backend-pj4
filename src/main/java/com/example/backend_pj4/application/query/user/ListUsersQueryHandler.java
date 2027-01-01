package com.example.backend_pj4.application.query.user;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.user.UserProfileResult;
import com.example.backend_pj4.application.mapper.UserResultMapper;
import com.example.backend_pj4.application.port.in.user.ListUsersQuery;
import com.example.backend_pj4.application.service.ActiveMembershipDetailsResolver;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.UserRepository;
import com.example.backend_pj4.domain.repository.filter.UserFilter;

@Service
public class ListUsersQueryHandler implements ListUsersQuery {

    private final UserRepository userRepository;
    private final UserResultMapper userResultMapper;
    private final ActiveMembershipDetailsResolver membershipDetailsResolver;

    public ListUsersQueryHandler(UserRepository userRepository, UserResultMapper userResultMapper,
                                 ActiveMembershipDetailsResolver membershipDetailsResolver) {
        this.userRepository = userRepository;
        this.userResultMapper = userResultMapper;
        this.membershipDetailsResolver = membershipDetailsResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<UserProfileResult> execute(UserFilter filter, PageQuery query) {
        var users = userRepository.find(filter, query);
        Set<String> userIds = users.items().stream().map(user -> user.getId()).collect(Collectors.toSet());
        var membershipDetails = membershipDetailsResolver.resolve(userIds);
        return users.map(user -> {
            var membership = membershipDetails.get(user.getId());
            return userResultMapper.toResult(user, membership != null,
                    membership == null ? null : membership.currentPlanName(),
                    membership == null ? null : membership.membershipEndDate());
        });
    }
}
