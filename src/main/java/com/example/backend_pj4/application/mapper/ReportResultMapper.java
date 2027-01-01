package com.example.backend_pj4.application.mapper;
import org.springframework.stereotype.Component;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.domain.model.Report;
import com.example.backend_pj4.domain.model.User;
import com.example.backend_pj4.application.service.StorageUrlResolver;
@Component
public class ReportResultMapper {
    private final StorageUrlResolver storageUrlResolver;

    public ReportResultMapper(StorageUrlResolver storageUrlResolver) {
        this.storageUrlResolver = storageUrlResolver;
    }

    public ReportResult toResult(Report r) {
        return toResult(r, null);
    }

    public ReportResult toResult(Report r, User reporter) {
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
            r.getCreatedAt(),
            reporter == null ? null : reporter.getName(),
            reporter == null ? null : storageUrlResolver.resolveAvatar(reporter.getProfileUrl()));
    }
}
