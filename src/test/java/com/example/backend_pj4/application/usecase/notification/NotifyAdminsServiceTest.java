package com.example.backend_pj4.application.usecase.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;
import com.example.backend_pj4.common.constants.enums.NotificationType;
import com.example.backend_pj4.domain.model.Notification;
import com.example.backend_pj4.domain.repository.NotificationRepository;
import com.example.backend_pj4.domain.repository.UserRepository;

class NotifyAdminsServiceTest {
    @Test
    void sendsEachActiveAdminTheSameDeepLinkReference() {
        var users = mock(UserRepository.class);
        var notifications = mock(NotificationRepository.class);
        when(users.findActiveAdminIds()).thenReturn(List.of("admin-1", "admin-2"));

        new NotifyAdminsService(users, notifications).execute(NotificationType.NEW_REFUND_REQUEST,
                "Yêu cầu hoàn tiền mới", "Có yêu cầu cần xử lý", NotificationReferenceType.PAYMENT_REFUND, "refund-1");

        var captured = ArgumentCaptor.forClass(Notification.class);
        verify(notifications, times(2)).save(captured.capture());
        assertThat(captured.getAllValues()).extracting(Notification::getUserId)
                .containsExactly("admin-1", "admin-2");
        assertThat(captured.getAllValues()).allSatisfy(item -> {
            assertThat(item.getReferenceType()).isEqualTo(NotificationReferenceType.PAYMENT_REFUND);
            assertThat(item.getReferenceId()).isEqualTo("refund-1");
            assertThat(item.getIsRead()).isFalse();
        });
        verify(users, times(1)).findActiveAdminIds();
    }
}
