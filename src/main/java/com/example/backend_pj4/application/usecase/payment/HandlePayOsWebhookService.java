package com.example.backend_pj4.application.usecase.payment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.port.in.payment.HandlePayOsWebhookUseCase;
import com.example.backend_pj4.application.port.out.PaymentGatewayPort;
import com.example.backend_pj4.application.port.out.PaymentGatewayPort.WebhookPayload;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.PaymentOrder;
import com.example.backend_pj4.domain.repository.PaymentOrderRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class HandlePayOsWebhookService implements HandlePayOsWebhookUseCase {

    private final PaymentGatewayPort paymentGatewayPort;
    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentSettlementService settlementService;

    public HandlePayOsWebhookService(
            PaymentGatewayPort paymentGatewayPort,
            PaymentOrderRepository paymentOrderRepository,
            PaymentSettlementService settlementService
    ) {
        this.paymentGatewayPort = paymentGatewayPort;
        this.paymentOrderRepository = paymentOrderRepository;
        this.settlementService = settlementService;
    }

    @Override
    @Transactional
    public void execute(String webhookBody) {
        WebhookPayload payload = paymentGatewayPort.verifyWebhookData(webhookBody);

        if (payload == null) {
            log.warn("PayOS webhook: payload is null");
            throw new CustomException(ErrorCode.PAYMENT_VERIFICATION_FAILED);
        }

        String orderCodeStr = String.valueOf(payload.orderCode());
        PaymentOrder order = paymentOrderRepository.findByTransactionCode(orderCodeStr)
                .orElse(null);

        if (order == null) {
            log.warn("PayOS webhook: order not found for orderCode={}", orderCodeStr);
            throw new CustomException(ErrorCode.PAYMENT_NOT_FOUND);
        }

        if ("PAID".equals(payload.status())) {
            settlementService.completePayment(order, payload.transactionId(), payload.amount());
        } else {
            settlementService.failPayment(order, "PayOS payment failed");
        }
    }
}
