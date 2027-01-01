package com.example.backend_pj4.application.port.in.notification;

import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;
import com.example.backend_pj4.common.constants.enums.NotificationType;

public interface NotifyAdminsUseCase {
    void execute(NotificationType type, String title, String content,
                 NotificationReferenceType referenceType, String referenceId);
}
