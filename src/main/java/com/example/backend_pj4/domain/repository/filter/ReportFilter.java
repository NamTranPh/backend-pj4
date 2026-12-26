package com.example.backend_pj4.domain.repository.filter;
import com.example.backend_pj4.common.constants.enums.*;
public record ReportFilter(String reporterId, ReportStatus status, ReportTargetType targetType, String search) {}
