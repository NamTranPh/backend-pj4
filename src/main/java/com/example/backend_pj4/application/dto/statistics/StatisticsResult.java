package com.example.backend_pj4.application.dto.statistics;

import java.math.BigDecimal;

public record StatisticsResult(long users, long movies, long episodes, long pendingReports,
                                   long qualifiedViews, BigDecimal netRevenue) {}
