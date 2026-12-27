package com.example.backend_pj4.presentation.report.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.example.backend_pj4.common.constants.enums.ReportReason;
import com.example.backend_pj4.common.constants.enums.ReportTargetType;

public record CreateReportRequest(@NotNull ReportTargetType targetType, @NotBlank @Size(max = 36) String targetId,
        @NotNull ReportReason reason, @Size(max = 2000) String description) {}
