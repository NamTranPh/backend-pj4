package com.example.backend_pj4.application.usecase.report;
import java.time.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.command.report.ResolveReportCommand;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.application.mapper.ReportResultMapper;
import com.example.backend_pj4.application.port.in.report.ResolveReportUseCase;
import com.example.backend_pj4.common.constants.*;
import com.example.backend_pj4.common.constants.enums.*;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.*;
@Service
@RequiredArgsConstructor
public class ResolveReportService implements ResolveReportUseCase {
    private final ReportRepository reports;
    private final UserRepository users;
    private final ReportResultMapper mapper;
    private final Clock clock;
    @Transactional
    public ReportResult execute(ResolveReportCommand c) {
        var admin = users.findById(c.adminId()).orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));
        if (admin.getRole() != UserRole.ADMIN || Boolean.TRUE.equals(admin.getIsBanned()))
            throw new CustomException(ErrorCode.ACCESS_DENIED);
        var report = reports.findByIdForUpdate(c.reportId()).orElseThrow(() -> new CustomException(ErrorCode.REPORT_NOT_FOUND));
        if (c.status() == null || c.status() == ReportStatus.PENDING
                || report.getStatus() == ReportStatus.RESOLVED || report.getStatus() == ReportStatus.REJECTED
                || report.getStatus() == c.status())
            throw new CustomException(ErrorCode.REPORT_INVALID_TRANSITION);
        if (c.adminNote() != null && c.adminNote().length() > 2000) throw new CustomException(ErrorCode.BAD_REQUEST);
        return mapper.toResult(reports.save(report.toBuilder().status(c.status()).resolvedBy(c.adminId())
                .adminNote(c.adminNote()).resolvedAt(c.status() == ReportStatus.REVIEWING ? null : LocalDateTime.now(clock)).build()));
    }
}
