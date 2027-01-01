package com.example.backend_pj4.application.usecase.payment;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.dto.payment.PaymentRefundResult;
import com.example.backend_pj4.application.mapper.PaymentRefundResultMapper;
import com.example.backend_pj4.application.port.in.payment.RequestMyRefundUseCase;
import com.example.backend_pj4.application.port.in.notification.NotifyAdminsUseCase;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.constants.enums.PaymentOrderStatus;
import com.example.backend_pj4.common.constants.enums.RefundStatus;
import com.example.backend_pj4.common.constants.enums.NotificationType;
import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.PaymentRefund;
import com.example.backend_pj4.domain.repository.PaymentOrderRepository;
import com.example.backend_pj4.domain.repository.PaymentRefundRepository;

@Service
public class RequestMyRefundService implements RequestMyRefundUseCase {
    private final PaymentOrderRepository orders;
    private final PaymentRefundRepository refunds;
    private final Clock clock;
    private final NotifyAdminsUseCase notifyAdmins;

    public RequestMyRefundService(PaymentOrderRepository orders, PaymentRefundRepository refunds, Clock clock,
                                  NotifyAdminsUseCase notifyAdmins) {
        this.orders = orders;
        this.refunds = refunds;
        this.clock = clock;
        this.notifyAdmins = notifyAdmins;
    }

    @Transactional
    public PaymentRefundResult execute(String userId, String paymentOrderId, String bankName,
                                       String accountName, String accountNumber, String reason) {
        var order = orders.findByIdForUpdate(paymentOrderId)
                .orElseThrow(() -> new CustomException(ErrorCode.RESOURCE_NOT_FOUND));
        if (!userId.equals(order.getUserId())) throw new CustomException(ErrorCode.RESOURCE_NOT_FOUND);
        if (order.getStatus() != PaymentOrderStatus.COMPLETED || order.getCompletedAt() == null)
            throw new CustomException(ErrorCode.PAYMENT_ORDER_NOT_REFUNDABLE);
        LocalDateTime now = LocalDateTime.ofInstant(clock.instant(), ZoneId.systemDefault());
        if (now.isAfter(order.getCompletedAt().plus(Duration.ofHours(24))))
            throw new CustomException(ErrorCode.REFUND_WINDOW_EXPIRED);
        if (!refunds.findByPaymentOrderId(paymentOrderId).isEmpty())
            throw new CustomException(ErrorCode.REFUND_ALREADY_REQUESTED);
        var refund = PaymentRefund.builder()
                .paymentOrderId(order.getId()).userId(userId)
                .amount(order.getPrice()).planName(order.getPlanName())
                .bankName(bankName.trim()).accountName(accountName.trim()).accountNumber(accountNumber.trim())
                .reason(reason.trim()).status(RefundStatus.REQUESTED)
                .requestedAt(now).createdAt(now).updatedAt(now).build();
        var saved = refunds.save(refund);
        notifyAdmins.execute(NotificationType.NEW_REFUND_REQUEST, "Yêu cầu hoàn tiền mới",
                "Có yêu cầu hoàn tiền toàn phần cần xử lý.", NotificationReferenceType.PAYMENT_REFUND, saved.getId());
        return PaymentRefundResultMapper.toResult(saved);
    }
}
