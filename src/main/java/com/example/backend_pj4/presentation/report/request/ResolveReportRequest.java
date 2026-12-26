package com.example.backend_pj4.presentation.report.request;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.example.backend_pj4.common.constants.enums.ReportStatus;
public record ResolveReportRequest(@NotNull ReportStatus status, @Size(max = 2000) String adminNote) {}
