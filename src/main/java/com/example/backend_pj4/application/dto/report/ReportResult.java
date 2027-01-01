package com.example.backend_pj4.application.dto.report;
import java.time.LocalDateTime;
import com.example.backend_pj4.common.constants.enums.*;
public record ReportResult(String id, String reporterId, ReportTargetType targetType, String targetId, ReportReason reason,
        String description, ReportStatus status, String resolvedBy, String adminNote, LocalDateTime resolvedAt,
        LocalDateTime createdAt, String reporterName, String reporterAvatarUrl) {}
