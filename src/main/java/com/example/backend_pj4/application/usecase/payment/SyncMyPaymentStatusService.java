package com.example.backend_pj4.application.usecase.payment;

import org.springframework.stereotype.Service;

import com.example.backend_pj4.application.dto.payment.PaymentOrderResult;
import com.example.backend_pj4.application.mapper.PaymentResultMapper;
import com.example.backend_pj4.application.port.in.payment.SyncMyPaymentStatusUseCase;
import com.example.backend_pj4.application.port.out.PaymentGatewayPort;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.constants.enums.PaymentOrderStatus;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.PaymentOrderRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SyncMyPaymentStatusService implements SyncMyPaymentStatusUseCase {

    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentGatewayPort paymentGatewayPort;
    private final PaymentSettlementService settlementService;

    public SyncMyPaymentStatusService(PaymentOrderRepository paymentOrderRepository,
                                      PaymentGatewayPort paymentGatewayPort,
                                      PaymentSettlementService settlementService) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.paymentGatewayPort = paymentGatewayPort;
        this.settlementService = settlementService;
    }

    @Override
    public PaymentOrderResult execute(String transactionCode, String userId) {
        var order = paymentOrderRepository.findByTransactionCode(transactionCode)
                .orElseThrow(() -> new CustomException(ErrorCode.PAYMENT_NOT_FOUND));
        if (!order.getUserId().equals(userId)) {
            throw new CustomException(ErrorCode.PAYMENT_NOT_FOUND);
        }

        if (order.getStatus() == PaymentOrderStatus.PENDING && order.getGatewayTransactionId() != null) {
            var status = paymentGatewayPort.getPaymentStatus(order.getGatewayTransactionId());
            if (status.orderCode() != parseOrderCode(transactionCode)) {
                log.warn("PayOS status orderCode mismatch for transactionCode={}", transactionCode);
                return PaymentResultMapper.toResult(order);
            }

            switch (status.status()) {
                case "PAID" -> settlementService.completePayment(order, order.getGatewayTransactionId(), status.amount());
                case "CANCELLED", "EXPIRED" -> settlementService.cancelPayment(order, "PayOS status: " + status.status());
                case "FAILED" -> settlementService.failPayment(order, "PayOS status: FAILED");
                default -> log.debug("PayOS order remains pending: {}", transactionCode);
            }
            order = paymentOrderRepository.findByTransactionCode(transactionCode).orElse(order);
        }

        return PaymentResultMapper.toResult(order);
    }

    private long parseOrderCode(String transactionCode) {
        try {
            return Long.parseLong(transactionCode);
        } catch (NumberFormatException e) {
            throw new CustomException(ErrorCode.PAYMENT_NOT_FOUND);
        }
    }
}
