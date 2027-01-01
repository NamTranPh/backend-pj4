package com.example.backend_pj4.application.usecase.report;
import java.time.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.example.backend_pj4.application.command.report.CreateReportCommand;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.application.mapper.ReportResultMapper;
import com.example.backend_pj4.application.port.in.report.CreateReportUseCase;
import com.example.backend_pj4.application.port.in.notification.NotifyAdminsUseCase;
import com.example.backend_pj4.common.constants.*;
import com.example.backend_pj4.common.constants.enums.*;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.Report;
import com.example.backend_pj4.domain.repository.*;
@Service
@RequiredArgsConstructor
public class CreateReportService implements CreateReportUseCase {
    private final ReportRepository reports;
    private final UserRepository users;
    private final MovieRepository movies;
    private final CommentRepository comments;
    private final ReportResultMapper mapper;
    private final Clock clock;
    private final NotifyAdminsUseCase notifyAdmins;
    @Transactional
    public ReportResult execute(CreateReportCommand c) {
        if (c.targetType() == null || c.reason() == null || c.targetId() == null || c.targetId().isBlank()
                || c.targetId().length() > 36 || (c.description() != null && c.description().length() > 2000))
            throw new CustomException(ErrorCode.BAD_REQUEST);
        var user = users.findByIdForUpdate(c.reporterId()).orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        if (Boolean.TRUE.equals(user.getIsBanned())) throw new CustomException(ErrorCode.ACCOUNT_BANNED);
        boolean exists = switch (c.targetType()) {
            case MOVIE -> movies.findById(c.targetId()).isPresent();
            case COMMENT -> comments.findById(c.targetId()).isPresent();
            case USER -> users.findById(c.targetId()).isPresent();
        };
        if (!exists) throw new CustomException(ErrorCode.RESOURCE_NOT_FOUND);
        if (reports.existsOpen(c.reporterId(), c.targetType(), c.targetId()))
            throw new CustomException(ErrorCode.REPORT_ALREADY_OPEN);
        var saved = reports.save(Report.builder().reporterId(c.reporterId()).targetType(c.targetType())
                .targetId(c.targetId()).reason(c.reason()).description(c.description()).status(ReportStatus.PENDING)
                .createdAt(LocalDateTime.now(clock)).build());
        notifyAdmins.execute(NotificationType.NEW_REPORT, "Báo cáo vi phạm mới",
                "Có báo cáo vi phạm cần kiểm duyệt.", NotificationReferenceType.REPORT, saved.getId());
        return mapper.toResult(saved);
    }
}
