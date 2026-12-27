package com.example.backend_pj4.application.command.report;
import com.example.backend_pj4.common.constants.enums.*;
public record CreateReportCommand(
    String reporterId,
    ReportTargetType targetType,
    String targetId,
    ReportReason reason, 
    String description
) {
}
