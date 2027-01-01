package com.example.backend_pj4.application.usecase.notification;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.Notification;
import com.example.backend_pj4.domain.repository.NotificationRepository;

class DeleteMyNotificationServiceTest {
    private final NotificationRepository notifications = mock(NotificationRepository.class);
    private final DeleteMyNotificationService service = new DeleteMyNotificationService(notifications);

    @Test
    void refusesToDeleteAnotherAccountsNotification() {
        when(notifications.findById("n1")).thenReturn(Optional.of(Notification.builder()
                .id("n1").userId("owner").build()));

        assertThatThrownBy(() -> service.execute("n1", "other"))
                .isInstanceOf(CustomException.class);
        verify(notifications, never()).softDelete(anyString(), anyString());
    }

    @Test
    void deletesOnlyOwnedNotification() {
        when(notifications.findById("n1")).thenReturn(Optional.of(Notification.builder()
                .id("n1").userId("owner").build()));

        service.execute("n1", "owner");

        verify(notifications).softDelete("n1", "owner");
    }
}
