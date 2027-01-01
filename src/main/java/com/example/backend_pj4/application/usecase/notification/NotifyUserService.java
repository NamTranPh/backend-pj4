package com.example.backend_pj4.application.usecase.notification;

import org.springframework.stereotype.Service;
import com.example.backend_pj4.application.port.in.notification.NotifyUserUseCase;
import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;
import com.example.backend_pj4.common.constants.enums.NotificationType;
import com.example.backend_pj4.domain.model.Notification;
import com.example.backend_pj4.domain.repository.NotificationRepository;

@Service
public class NotifyUserService implements NotifyUserUseCase {
    private final NotificationRepository notifications;
    public NotifyUserService(NotificationRepository notifications) { this.notifications = notifications; }
    @Override public void execute(String userId, NotificationType type, String title, String content,
                                  NotificationReferenceType referenceType, String referenceId) {
        notifications.save(Notification.builder().userId(userId).type(type).title(title).content(content)
                .referenceType(referenceType).referenceId(referenceId).isRead(false).build());
    }
}
