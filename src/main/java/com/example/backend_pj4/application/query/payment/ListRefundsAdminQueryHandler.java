package com.example.backend_pj4.application.query.payment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.payment.PaymentRefundResult;
import com.example.backend_pj4.application.mapper.PaymentRefundResultMapper;
import com.example.backend_pj4.application.port.in.payment.ListRefundsAdminQuery;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.PaymentRefundRepository;
import com.example.backend_pj4.domain.repository.filter.PaymentRefundFilter;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.application.service.StorageUrlResolver;

@Service
public class ListRefundsAdminQueryHandler implements ListRefundsAdminQuery {

    private final PaymentRefundRepository paymentRefundRepository;
    private final StorageUrlResolver storageUrlResolver;

    public ListRefundsAdminQueryHandler(PaymentRefundRepository paymentRefundRepository, StorageUrlResolver storageUrlResolver) {
        this.paymentRefundRepository = paymentRefundRepository;
        this.storageUrlResolver = storageUrlResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<PaymentRefundResult> execute(PaymentRefundFilter filter, PageQuery query) {
        return paymentRefundRepository.findWithFilter(filter, query)
                .map(refund -> PaymentRefundResultMapper.toResult(refund,
                        storageUrlResolver.resolveAvatar(refund.getUserAvatarUrl())));
    }

    @Transactional(readOnly = true)
    public PaymentRefundResult getById(String refundId) {
        return paymentRefundRepository.findById(refundId)
                .map(refund -> PaymentRefundResultMapper.toResult(refund,
                        storageUrlResolver.resolveAvatar(refund.getUserAvatarUrl())))
                .orElseThrow(() -> new CustomException(ErrorCode.REFUND_NOT_FOUND));
    }
}
