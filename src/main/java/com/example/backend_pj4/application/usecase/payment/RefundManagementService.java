package com.example.backend_pj4.application.usecase.payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.payment.PaymentRefundResult;
import com.example.backend_pj4.application.mapper.PaymentRefundResultMapper;
import com.example.backend_pj4.application.port.in.payment.ProcessRefundUseCase;
import com.example.backend_pj4.application.port.in.payment.RejectRefundUseCase;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;
import com.example.backend_pj4.common.constants.enums.NotificationType;
import com.example.backend_pj4.common.constants.enums.PaymentOrderStatus;
import com.example.backend_pj4.common.constants.enums.RefundStatus;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.Notification;
import com.example.backend_pj4.domain.model.PaymentOrder;
import com.example.backend_pj4.domain.model.PaymentRefund;
import com.example.backend_pj4.domain.repository.MembershipRepository;
import com.example.backend_pj4.domain.repository.NotificationRepository;
import com.example.backend_pj4.domain.repository.PaymentOrderRepository;
import com.example.backend_pj4.domain.repository.PaymentRefundRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RefundManagementService implements ProcessRefundUseCase, RejectRefundUseCase {

    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentRefundRepository paymentRefundRepository;
    private final MembershipRepository membershipRepository;
    private final NotificationRepository notificationRepository;

    public RefundManagementService(
            PaymentOrderRepository paymentOrderRepository,
            PaymentRefundRepository paymentRefundRepository,
            MembershipRepository membershipRepository,
            NotificationRepository notificationRepository
    ) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.paymentRefundRepository = paymentRefundRepository;
        this.membershipRepository = membershipRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public PaymentRefundResult execute(String refundId, String refundTransactionCode, String adminNote, String adminId) {
        PaymentRefund refund = paymentRefundRepository.findByIdForUpdate(refundId)
                .orElseThrow(() -> new CustomException(ErrorCode.REFUND_NOT_FOUND, "Không tìm thấy yêu cầu hoàn tiền: " + refundId));

        if (refund.getStatus() != RefundStatus.REQUESTED) {
            throw new CustomException(ErrorCode.REFUND_CANNOT_BE_PROCESSED,
                    "Yêu cầu hoàn tiền đã ở trạng thái " + refund.getStatus() + ", không thể xử lý tiếp");
        }

        PaymentOrder order = paymentOrderRepository.findByIdForUpdate(refund.getPaymentOrderId())
                .orElseThrow(() -> new CustomException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đơn hàng: " + refund.getPaymentOrderId()));
        if (order.getStatus() != PaymentOrderStatus.COMPLETED || refund.getAmount().compareTo(order.getPrice()) != 0
                || (order.getRefundedAmount() != null && order.getRefundedAmount().signum() > 0)) {
            throw new CustomException(ErrorCode.PAYMENT_ORDER_NOT_REFUNDABLE);
        }

        // Cập nhật số tiền đã hoàn và trạng thái đơn hàng
        BigDecimal currentRefunded = order.getRefundedAmount() != null ? order.getRefundedAmount() : BigDecimal.ZERO;
        BigDecimal newRefunded = currentRefunded.add(refund.getAmount());

        PaymentOrder updatedOrder = order.toBuilder()
                .status(PaymentOrderStatus.REFUNDED)
                .refundedAt(LocalDateTime.now())
                .refundedAmount(newRefunded)
                .build();
        paymentOrderRepository.save(updatedOrder);

        // Thu hồi hoặc rút ngắn thời hạn Membership tương ứng
        membershipRepository.findActiveByUserId(order.getUserId())
                .filter(membership -> order.getMembershipPlanId().equals(membership.getMembershipPlanId()))
                .ifPresent(membership -> {
            LocalDate newEndDate = membership.getEndDate().minusDays(order.getDurationDays());
            if (!newEndDate.isAfter(LocalDate.now())) {
                membership = membership.toBuilder()
                        .isActive(false)
                        .endDate(LocalDate.now())
                        .updatedAt(LocalDateTime.now())
                        .build();
            } else {
                membership = membership.toBuilder()
                        .endDate(newEndDate)
                        .updatedAt(LocalDateTime.now())
                        .build();
            }
            membershipRepository.save(membership);
            log.info("Adjusted membership for userId={} newEndDate={} isActive={}",
                    membership.getUserId(), membership.getEndDate(), membership.getIsActive());
        });

        // Gửi thông báo đến người dùng
        notificationRepository.save(Notification.builder()
                .userId(order.getUserId())
                .type(NotificationType.SYSTEM)
                .title("Hoàn tiền thành công")
                .content("Yêu cầu hoàn tiền " + refund.getAmount() + " đ cho đơn hàng #" + order.getTransactionCode() + " đã được thực hiện thành công.")
                .referenceType(NotificationReferenceType.MEMBERSHIP)
                .referenceId(order.getMembershipPlanId())
                .isRead(false)
                .build());

        // Cập nhật phiếu hoàn tiền
        PaymentRefund processedRefund = refund.toBuilder()
                .status(RefundStatus.COMPLETED)
                .refundTransactionCode(refundTransactionCode)
                .adminNote(adminNote)
                .processedBy(adminId)
                .processedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        PaymentRefund savedRefund = paymentRefundRepository.save(processedRefund);
        log.info("Processed refund id={} orderId={} txCode={} by adminId={}",
                savedRefund.getId(), order.getId(), refundTransactionCode, adminId);
        return PaymentRefundResultMapper.toResult(savedRefund);
    }

    @Override
    @Transactional
    public PaymentRefundResult reject(String refundId, String adminNote, String adminId) {
        PaymentRefund refund = paymentRefundRepository.findByIdForUpdate(refundId)
                .orElseThrow(() -> new CustomException(ErrorCode.REFUND_NOT_FOUND));
        if (refund.getStatus() != RefundStatus.REQUESTED) {
            throw new CustomException(ErrorCode.REFUND_CANNOT_BE_PROCESSED);
        }
        PaymentRefund rejected = refund.toBuilder()
                .status(RefundStatus.REJECTED).adminNote(adminNote).processedBy(adminId)
                .processedAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
        PaymentRefund saved = paymentRefundRepository.save(rejected);
        notificationRepository.save(Notification.builder()
                .userId(refund.getUserId()).type(NotificationType.SYSTEM)
                .title("Yêu cầu hoàn tiền bị từ chối")
                .content("Yêu cầu hoàn tiền của bạn đã bị từ chối. Vui lòng xem ghi chú trong lịch sử yêu cầu.")
                .referenceType(NotificationReferenceType.MEMBERSHIP)
                .referenceId(refund.getPaymentOrderId()).isRead(false).build());
        return PaymentRefundResultMapper.toResult(saved);
    }
}
