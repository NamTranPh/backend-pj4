package com.example.backend_pj4.application.usecase.notification;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.port.in.notification.MarkAllNotificationsReadUseCase;
import com.example.backend_pj4.domain.repository.NotificationRepository;

@Service
public class MarkAllNotificationsReadService implements MarkAllNotificationsReadUseCase {
    private final NotificationRepository notifications;
    public MarkAllNotificationsReadService(NotificationRepository notifications) { this.notifications = notifications; }
    @Transactional
    public void execute(String userId) { notifications.markAllAsRead(userId); }
}
