package com.example.backend_pj4.application.usecase.payment;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import com.example.backend_pj4.common.constants.enums.PaymentOrderStatus;
import com.example.backend_pj4.common.constants.enums.RefundStatus;
import com.example.backend_pj4.domain.model.PaymentOrder;
import com.example.backend_pj4.domain.model.PaymentRefund;
import com.example.backend_pj4.domain.repository.MembershipRepository;
import com.example.backend_pj4.domain.repository.NotificationRepository;
import com.example.backend_pj4.domain.repository.PaymentOrderRepository;
import com.example.backend_pj4.domain.repository.PaymentRefundRepository;

class RefundManagementServiceTest {
    private final PaymentOrderRepository orders = mock(PaymentOrderRepository.class);
    private final PaymentRefundRepository refunds = mock(PaymentRefundRepository.class);
    private final MembershipRepository memberships = mock(MembershipRepository.class);
    private final NotificationRepository notifications = mock(NotificationRepository.class);
    private final RefundManagementService service = new RefundManagementService(orders, refunds, memberships, notifications);

    @Test void processingFullRefundMarksOrderAndRefundCompleted() {
        var refund = PaymentRefund.builder().id("refund").paymentOrderId("order").userId("user")
                .amount(new BigDecimal("99000.00")).status(RefundStatus.REQUESTED).build();
        var order = PaymentOrder.builder().id("order").userId("user").status(PaymentOrderStatus.COMPLETED)
                .price(new BigDecimal("99000.00")).membershipPlanId("plan").durationDays(30).build();
        when(refunds.findByIdForUpdate("refund")).thenReturn(Optional.of(refund));
        when(orders.findByIdForUpdate("order")).thenReturn(Optional.of(order));
        when(refunds.save(any())).thenAnswer(call -> call.getArgument(0));
        when(memberships.findActiveByUserId("user")).thenReturn(Optional.empty());

        var result = service.execute("refund", "bank-transfer-1", "Done", "admin");

        assertThat(result.status()).isEqualTo("COMPLETED");
        var savedOrder = ArgumentCaptor.forClass(PaymentOrder.class);
        verify(orders).save(savedOrder.capture());
        assertThat(savedOrder.getValue().getStatus()).isEqualTo(PaymentOrderStatus.REFUNDED);
        assertThat(savedOrder.getValue().getRefundedAmount()).isEqualByComparingTo("99000.00");
    }

    @Test void rejectionKeepsMembershipAndPaymentOrder() {
        when(refunds.findByIdForUpdate("refund")).thenReturn(Optional.of(PaymentRefund.builder()
                .id("refund").userId("user").paymentOrderId("order").status(RefundStatus.REQUESTED).build()));
        when(refunds.save(any())).thenAnswer(call -> call.getArgument(0));

        var result = service.reject("refund", "Not eligible", "admin");

        assertThat(result.status()).isEqualTo("REJECTED");
        verifyNoInteractions(orders, memberships);
    }
}
