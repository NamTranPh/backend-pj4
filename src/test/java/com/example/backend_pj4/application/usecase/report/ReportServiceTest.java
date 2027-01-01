package com.example.backend_pj4.application.usecase.report;

import com.example.backend_pj4.application.command.report.*;
import com.example.backend_pj4.application.mapper.ReportResultMapper;
import com.example.backend_pj4.common.constants.enums.*;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.*;
import com.example.backend_pj4.domain.repository.*;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.backend_pj4.application.service.StorageUrlResolver;

class ReportServiceTest {
    final ReportRepository reports = mock(ReportRepository.class);
    final UserRepository users = mock(UserRepository.class);
    final MovieRepository movies = mock(MovieRepository.class);
    final CommentRepository comments = mock(CommentRepository.class);
    final Clock clock = Clock.fixed(Instant.parse("2026-12-13T00:00:00Z"), ZoneOffset.UTC);
    final ReportResultMapper reportMapper = new ReportResultMapper(mock(StorageUrlResolver.class));
    final CreateReportService create = new CreateReportService(reports, users, movies, comments, reportMapper, clock,
            mock(com.example.backend_pj4.application.port.in.notification.NotifyAdminsUseCase.class));

    void actor() {
        when(users.findByIdForUpdate("u")).thenReturn(Optional.of(User.builder().id("u").isBanned(false).build()));
        when(movies.findById("m")).thenReturn(Optional.of(Movie.builder().id("m").build()));
        when(reports.save(any())).thenAnswer(i -> i.getArgument(0));
    }
    CreateReportCommand command() { return new CreateReportCommand("u", ReportTargetType.MOVIE, "m", ReportReason.BROKEN_CONTENT, "Broken"); }

    @Test void createsPendingReportForExistingTarget() {
        actor();
        var result = create.execute(command());
        assertThat(result.reporterId()).isEqualTo("u");
        assertThat(result.status()).isEqualTo(ReportStatus.PENDING);
        assertThat(result.targetId()).isEqualTo("m");
    }
    @Test void rejectsMissingTarget() {
        actor(); when(movies.findById("m")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> create.execute(command())).isInstanceOf(CustomException.class);
        verify(reports, never()).save(any());
    }
    @Test void rejectsMissingReason() {
        assertThatThrownBy(() -> create.execute(new CreateReportCommand("u", ReportTargetType.MOVIE, "m", null, null)))
                .isInstanceOf(CustomException.class);
    }
    @Test void rejectsDuplicateOpenReport() {
        actor(); when(reports.existsOpen("u", ReportTargetType.MOVIE, "m")).thenReturn(true);
        assertThatThrownBy(() -> create.execute(command())).isInstanceOf(CustomException.class);
        verify(reports, never()).save(any());
    }
    @Test void terminalReportCannotBeResolvedAgainAndNonAdminCannotResolve() {
        var resolve = new ResolveReportService(reports, users, reportMapper, clock);
        when(users.findById("a")).thenReturn(Optional.of(User.builder().id("a").role(UserRole.ADMIN).build()));
        when(reports.findByIdForUpdate("r")).thenReturn(Optional.of(Report.builder().id("r").status(ReportStatus.RESOLVED).build()));
        assertThatThrownBy(() -> resolve.execute(new ResolveReportCommand("a", "r", ReportStatus.REJECTED, null)))
                .isInstanceOf(CustomException.class);
        when(users.findById("a")).thenReturn(Optional.of(User.builder().id("a").role(UserRole.USER).build()));
        assertThatThrownBy(() -> resolve.execute(new ResolveReportCommand("a", "r", ReportStatus.RESOLVED, null)))
                .isInstanceOf(CustomException.class);
    }
}
