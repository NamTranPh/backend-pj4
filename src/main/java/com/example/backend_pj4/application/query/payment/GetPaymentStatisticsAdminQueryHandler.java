package com.example.backend_pj4.application.query.payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.payment.AdminPaymentStatisticsResult;
import com.example.backend_pj4.application.port.in.payment.GetPaymentStatisticsAdminQuery;
import com.example.backend_pj4.common.constants.enums.PaymentOrderStatus;
import com.example.backend_pj4.domain.model.PaymentOrder;
import com.example.backend_pj4.domain.repository.PaymentOrderRepository;

@Service
public class GetPaymentStatisticsAdminQueryHandler implements GetPaymentStatisticsAdminQuery {

    private final PaymentOrderRepository paymentOrderRepository;

    public GetPaymentStatisticsAdminQueryHandler(PaymentOrderRepository paymentOrderRepository) {
        this.paymentOrderRepository = paymentOrderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminPaymentStatisticsResult execute(LocalDate fromDate, LocalDate toDate) {
        LocalDateTime start = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime end = toDate != null ? toDate.atTime(LocalTime.MAX) : LocalDateTime.now();

        List<PaymentOrder> orders = paymentOrderRepository.findAllByCreatedAtBetween(start, end);

        long totalOrders = orders.size();
        long paidOrders = 0;
        long completedOrders = 0;
        long pendingOrders = 0;
        long cancelledOrders = 0;
        long failedOrders = 0;
        long refundedOrders = 0;

        BigDecimal grossRevenue = BigDecimal.ZERO;
        BigDecimal totalRefunded = BigDecimal.ZERO;

        for (PaymentOrder order : orders) {
            PaymentOrderStatus status = order.getStatus();
            if (status == null) continue;

            switch (status) {
                case COMPLETED -> {
                    paidOrders++;
                    completedOrders++;
                    if (order.getPrice() != null) grossRevenue = grossRevenue.add(order.getPrice());
                }
                case PENDING -> pendingOrders++;
                case CANCELLED -> cancelledOrders++;
                case FAILED -> failedOrders++;
                case REFUNDED -> {
                    paidOrders++;
                    refundedOrders++;
                    if (order.getPrice() != null) grossRevenue = grossRevenue.add(order.getPrice());
                    if (order.getRefundedAmount() != null) totalRefunded = totalRefunded.add(order.getRefundedAmount());
                }
            }
        }

        BigDecimal netRevenue = grossRevenue.subtract(totalRefunded);
        double successRate = totalOrders > 0
                ? ((double) (completedOrders + refundedOrders) / totalOrders) * 100.0
                : 0.0;

        return new AdminPaymentStatisticsResult(
                grossRevenue,
                totalRefunded,
                netRevenue,
                totalOrders,
                paidOrders,
                completedOrders,
                pendingOrders,
                cancelledOrders,
                failedOrders,
                refundedOrders,
                Math.round(successRate * 10.0) / 10.0
        );
    }
}
