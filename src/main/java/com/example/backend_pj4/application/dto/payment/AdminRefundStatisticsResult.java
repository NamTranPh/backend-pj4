package com.example.backend_pj4.application.dto.payment;

import java.math.BigDecimal;

public record AdminRefundStatisticsResult(
        long totalRequests,
        BigDecimal totalRefundedAmount,
        long completedRequests,
        long pendingRequests,
        long rejectedRequests
) {}
