package com.example.backend_pj4.domain.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.example.backend_pj4.common.constants.enums.AccountStatus;
import com.example.backend_pj4.common.constants.enums.UserRole;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.model.User;
import com.example.backend_pj4.domain.repository.filter.UserFilter;

public interface UserRepository {
    Optional<User> findByIdForUpdate(String id);
    User save(User user);
    PageResult<User> find(UserFilter filter, PageQuery query);
    Optional<User> findById(String id);
    List<User> findByIds(Collection<String> ids);
    Optional<User> findByEmail(String email); /** Tìm kiếm người dùng theo email (không phân biệt hoa/thường). */
    boolean existsByEmail(String email);
    long countByRole(UserRole role);
    long countByRoleAndAccountStatus(UserRole role, AccountStatus accountStatus);
    long countBannedByRole(UserRole role);
    List<String> findActiveAdminIds();
    void deleteById(String id);
}
