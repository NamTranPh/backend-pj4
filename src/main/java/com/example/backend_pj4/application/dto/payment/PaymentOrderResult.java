package com.example.backend_pj4.application.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentOrderResult(
        String id,
        String userName,
        String userAvatarUrl,
        String planName,
        BigDecimal price,
        String status,
        String transactionCode,
        String checkoutUrl,
        String gateway,
        Integer durationDays,
        String failureReason,
        LocalDateTime requestedAt,
        LocalDateTime completedAt,
        LocalDateTime failedAt,
        LocalDateTime cancelledAt,
        LocalDateTime refundedAt,
        BigDecimal refundedAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
