package com.example.backend_pj4.application.command.report;
import com.example.backend_pj4.common.constants.enums.ReportStatus;
public record ResolveReportCommand(
    String adminId,
    String reportId,
    ReportStatus status,
    String adminNote
) {
}
