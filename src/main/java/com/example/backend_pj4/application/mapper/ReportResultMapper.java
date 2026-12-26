package com.example.backend_pj4.application.mapper;
import org.springframework.stereotype.Component;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.domain.model.Report;
@Component
public class ReportResultMapper {
    public ReportResult toResult(Report r) {
        return new ReportResult(
            r.getId(),
            r.getReporterId(),
            r.getTargetType(), 
            r.getTargetId(), 
            r.getReason(),
            r.getDescription(),
            r.getStatus(),
            r.getResolvedBy(),
            r.getAdminNote(),
            r.getResolvedAt(),
            r.getCreatedAt());
    }
}
