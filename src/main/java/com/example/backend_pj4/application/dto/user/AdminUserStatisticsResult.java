package com.example.backend_pj4.application.dto.user;

public record AdminUserStatisticsResult(
        long totalUsers,
        long activeUsers,
        long vipMembers,
        long bannedUsers
) {}
