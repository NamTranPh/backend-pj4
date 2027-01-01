package com.example.backend_pj4.application.port.in.payment;

import com.example.backend_pj4.application.dto.payment.PaymentRefundResult;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;

public interface ListMyRefundsQuery {
    PageResult<PaymentRefundResult> execute(String userId, PageQuery query);
    PaymentRefundResult getById(String userId, String refundId);
}
