package com.example.backend_pj4.domain.model;

import java.math.BigDecimal;

public record RefundStatisticsSnapshot(
        long totalRequests,
        BigDecimal totalRefundedAmount,
        long completedRequests,
        long pendingRequests,
        long rejectedRequests
) {}
