package com.example.backend_pj4.application.usecase.notification;

import org.springframework.stereotype.Service;
import com.example.backend_pj4.application.port.in.notification.NotifyAdminsUseCase;
import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;
import com.example.backend_pj4.common.constants.enums.NotificationType;
import com.example.backend_pj4.domain.model.Notification;
import com.example.backend_pj4.domain.repository.NotificationRepository;
import com.example.backend_pj4.domain.repository.UserRepository;

@Service
public class NotifyAdminsService implements NotifyAdminsUseCase {
    private final UserRepository users;
    private final NotificationRepository notifications;

    public NotifyAdminsService(UserRepository users, NotificationRepository notifications) {
        this.users = users;
        this.notifications = notifications;
    }

    @Override
    public void execute(NotificationType type, String title, String content,
                        NotificationReferenceType referenceType, String referenceId) {
        for (String adminId : users.findActiveAdminIds()) {
            notifications.save(Notification.builder().userId(adminId).type(type)
                    .title(title).content(content).referenceType(referenceType)
                    .referenceId(referenceId).isRead(false).build());
        }
    }
}
