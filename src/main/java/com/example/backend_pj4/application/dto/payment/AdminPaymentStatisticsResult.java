package com.example.backend_pj4.application.dto.payment;

import java.math.BigDecimal;

public record AdminPaymentStatisticsResult(
        BigDecimal grossRevenue,
        BigDecimal totalRefunded,
        BigDecimal netRevenue,
        long totalOrders,
        long paidOrders,
        long completedOrders,
        long pendingOrders,
        long cancelledOrders,
        long failedOrders,
        long refundedOrders,
        double successRate
) {}
