package com.example.backend_pj4.application.port.in.user;

import com.example.backend_pj4.application.dto.user.AdminUserStatisticsResult;

public interface GetAdminUserStatisticsQuery {
    AdminUserStatisticsResult execute();
}
