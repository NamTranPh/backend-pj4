package com.example.backend_pj4.domain.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.model.PaymentRefund;
import com.example.backend_pj4.domain.model.RefundStatisticsSnapshot;
import com.example.backend_pj4.domain.repository.filter.PaymentRefundFilter;

public interface PaymentRefundRepository {
    PaymentRefund save(PaymentRefund refund);
    Optional<PaymentRefund> findById(String id);
    Optional<PaymentRefund> findByIdForUpdate(String id);
    List<PaymentRefund> findByPaymentOrderId(String paymentOrderId);
    PageResult<PaymentRefund> findWithFilter(PaymentRefundFilter filter, PageQuery query);
    RefundStatisticsSnapshot getStatistics(LocalDate fromDate, LocalDate toDate);
}
