package com.example.backend_pj4.application.usecase.notification;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.port.in.notification.DeleteMyNotificationUseCase;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.NotificationRepository;

@Service
public class DeleteMyNotificationService implements DeleteMyNotificationUseCase {
    private final NotificationRepository notifications;
    public DeleteMyNotificationService(NotificationRepository notifications) { this.notifications = notifications; }
    @Transactional
    public void execute(String id, String userId) {
        var notification = notifications.findById(id).orElseThrow(() -> new CustomException(ErrorCode.RESOURCE_NOT_FOUND));
        if (!userId.equals(notification.getUserId())) throw new CustomException(ErrorCode.RESOURCE_NOT_FOUND);
        notifications.softDelete(id, userId);
    }
}
