package com.example.backend_pj4.presentation.report;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend_pj4.application.command.report.ResolveReportCommand;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.application.port.in.report.ListReportsAdminQuery;
import com.example.backend_pj4.application.port.in.report.GetAdminReportQuery;
import com.example.backend_pj4.application.port.in.report.ResolveReportUseCase;
import com.example.backend_pj4.common.annotation.AuthRequired;
import com.example.backend_pj4.common.annotation.AuthResultUser;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.filter.ReportFilter;
import com.example.backend_pj4.infrastructure.security.AppUserDetails;
import com.example.backend_pj4.presentation.common.request.PageableFactory;
import com.example.backend_pj4.presentation.report.request.RequestAdminReportDto;
import com.example.backend_pj4.presentation.report.request.ResolveReportRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Reports - Admin")
@RestController
@AuthRequired
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/reports")
public class AdminReportController {
    private final ResolveReportUseCase write;
    private final ListReportsAdminQuery list;
    private final GetAdminReportQuery detail;

    @Operation(summary = "Lấy chi tiết báo cáo theo ID. Quyền truy cập: ADMIN.")
    @GetMapping("/{id}")
    public ReportResult detail(@PathVariable String id) { return detail.execute(id); }

    @Operation(summary = "Giải quyết báo cáo. Quyền truy cập: ADMIN.")
    @PatchMapping("/{id}/resolve")
    public ReportResult resolve(@PathVariable String id, @Valid @RequestBody ResolveReportRequest request,
            @AuthResultUser UserDetails principal) {
        return write.execute(new ResolveReportCommand(AppUserDetails.userIdOf(principal),
                id, request.status(), request.adminNote()));
    }

    @Operation(summary = "Lấy danh sách báo cáo (phân trang và lọc). Quyền truy cập: ADMIN.")
    @GetMapping
    public PageResult<ReportResult> list(
            @ParameterObject @ModelAttribute RequestAdminReportDto query) {
        return list.execute(new ReportFilter(null, query.getStatus(), query.getTargetType(), query.search()),
                PageableFactory.create(query, ListReportsAdminQuery.SORTABLE, ListReportsAdminQuery.DEFAULT_SORT));
    }
}
