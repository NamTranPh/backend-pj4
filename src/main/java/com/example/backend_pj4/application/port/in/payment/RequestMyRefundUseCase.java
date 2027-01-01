package com.example.backend_pj4.application.port.in.payment;

import com.example.backend_pj4.application.dto.payment.PaymentRefundResult;

public interface RequestMyRefundUseCase {
    PaymentRefundResult execute(String userId, String paymentOrderId, String bankName,
                                String accountName, String accountNumber, String reason);
}
