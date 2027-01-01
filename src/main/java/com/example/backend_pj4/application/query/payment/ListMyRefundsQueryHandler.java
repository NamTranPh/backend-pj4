package com.example.backend_pj4.application.query.payment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.dto.payment.PaymentRefundResult;
import com.example.backend_pj4.application.mapper.PaymentRefundResultMapper;
import com.example.backend_pj4.application.port.in.payment.ListMyRefundsQuery;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.PaymentRefundRepository;
import com.example.backend_pj4.domain.repository.filter.PaymentRefundFilter;

@Service
@Transactional(readOnly = true)
public class ListMyRefundsQueryHandler implements ListMyRefundsQuery {
    private final PaymentRefundRepository refunds;
    public ListMyRefundsQueryHandler(PaymentRefundRepository refunds) { this.refunds = refunds; }

    public PageResult<PaymentRefundResult> execute(String userId, PageQuery query) {
        return refunds.findWithFilter(new PaymentRefundFilter(null, null, userId, null, null, null), query)
                .map(PaymentRefundResultMapper::toResult);
    }

    public PaymentRefundResult getById(String userId, String refundId) {
        var refund = refunds.findById(refundId)
                .filter(item -> userId.equals(item.getUserId()))
                .orElseThrow(() -> new CustomException(ErrorCode.REFUND_NOT_FOUND));
        return PaymentRefundResultMapper.toResult(refund);
    }
}
