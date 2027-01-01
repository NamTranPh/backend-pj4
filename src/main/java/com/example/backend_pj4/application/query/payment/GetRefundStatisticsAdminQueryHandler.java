package com.example.backend_pj4.application.query.payment;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.payment.AdminRefundStatisticsResult;
import com.example.backend_pj4.application.port.in.payment.GetRefundStatisticsAdminQuery;
import com.example.backend_pj4.domain.model.RefundStatisticsSnapshot;
import com.example.backend_pj4.domain.repository.PaymentRefundRepository;

@Service
public class GetRefundStatisticsAdminQueryHandler implements GetRefundStatisticsAdminQuery {

    private final PaymentRefundRepository paymentRefundRepository;

    public GetRefundStatisticsAdminQueryHandler(PaymentRefundRepository paymentRefundRepository) {
        this.paymentRefundRepository = paymentRefundRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminRefundStatisticsResult execute(LocalDate fromDate, LocalDate toDate) {
        RefundStatisticsSnapshot snapshot = paymentRefundRepository.getStatistics(fromDate, toDate);
        return new AdminRefundStatisticsResult(
                snapshot.totalRequests(),
                snapshot.totalRefundedAmount(),
                snapshot.completedRequests(),
                snapshot.pendingRequests(),
                snapshot.rejectedRequests());
    }
}
