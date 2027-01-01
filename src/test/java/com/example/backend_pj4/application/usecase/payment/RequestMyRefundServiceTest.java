package com.example.backend_pj4.application.usecase.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.example.backend_pj4.common.constants.enums.PaymentOrderStatus;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.PaymentOrder;
import com.example.backend_pj4.domain.model.PaymentRefund;
import com.example.backend_pj4.domain.repository.PaymentOrderRepository;
import com.example.backend_pj4.domain.repository.PaymentRefundRepository;

class RequestMyRefundServiceTest {
    private final PaymentOrderRepository orders = mock(PaymentOrderRepository.class);
    private final PaymentRefundRepository refunds = mock(PaymentRefundRepository.class);
    private final LocalDateTime completed = LocalDateTime.of(2026, 12, 30, 12, 0);
    private final PaymentOrder order = PaymentOrder.builder().id("order").userId("user")
            .status(PaymentOrderStatus.COMPLETED).completedAt(completed)
            .price(new BigDecimal("99000.00")).planName("VIP").build();

    @Test void within24HoursUsesServerPriceAndStoresBankDetails() {
        when(orders.findByIdForUpdate("order")).thenReturn(Optional.of(order));
        when(refunds.findByPaymentOrderId("order")).thenReturn(List.of());
        when(refunds.save(any())).thenAnswer(call -> call.getArgument(0));
        var service = serviceAt("2026-12-31T12:00:00Z");

        var result = service.execute("user", "order", "Bank", "Account Name", "123456", "Reason");

        assertThat(result.amount()).isEqualByComparingTo("99000.00");
        assertThat(result.planName()).isEqualTo("VIP");
        assertThat(result.bankName()).isEqualTo("Bank");
        assertThat(result.accountNumber()).isEqualTo("123456");
        verify(refunds).save(argThat(refund -> refund.getId() == null));
    }

    @Test void after24HoursRejectsWithoutSaving() {
        when(orders.findByIdForUpdate("order")).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> serviceAt("2026-12-31T12:00:01Z")
                .execute("user", "order", "Bank", "Name", "123", "Reason"))
                .isInstanceOf(CustomException.class);
        verify(refunds, never()).save(any(PaymentRefund.class));
    }

    @Test void anotherUserCannotRequestRefund() {
        when(orders.findByIdForUpdate("order")).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> serviceAt("2026-12-31T11:00:00Z")
                .execute("other", "order", "Bank", "Name", "123", "Reason"))
                .isInstanceOf(CustomException.class);
        verify(refunds, never()).save(any(PaymentRefund.class));
    }

    @Test void duplicateRequestIsRejected() {
        when(orders.findByIdForUpdate("order")).thenReturn(Optional.of(order));
        when(refunds.findByPaymentOrderId("order")).thenReturn(List.of(PaymentRefund.builder().id("existing").build()));
        assertThatThrownBy(() -> serviceAt("2026-12-31T11:00:00Z")
                .execute("user", "order", "Bank", "Name", "123", "Reason"))
                .isInstanceOf(CustomException.class);
        verify(refunds, never()).save(any(PaymentRefund.class));
    }

    private RequestMyRefundService serviceAt(String instant) {
        return new RequestMyRefundService(orders, refunds, Clock.fixed(
                LocalDateTime.parse(instant.replace("Z", "")).atZone(ZoneId.systemDefault()).toInstant(), ZoneOffset.UTC),
                org.mockito.Mockito.mock(com.example.backend_pj4.application.port.in.notification.NotifyAdminsUseCase.class));
    }
}
