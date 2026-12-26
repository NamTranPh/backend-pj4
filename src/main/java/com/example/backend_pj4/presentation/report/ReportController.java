package com.example.backend_pj4.presentation.report;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend_pj4.application.command.report.CreateReportCommand;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.application.port.in.report.CreateReportUseCase;
import com.example.backend_pj4.application.port.in.report.ListMyReportsQuery;
import com.example.backend_pj4.common.annotation.AuthRequired;
import com.example.backend_pj4.common.annotation.AuthResultUser;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.infrastructure.security.AppUserDetails;
import com.example.backend_pj4.presentation.common.request.PageQueryParamDto;
import com.example.backend_pj4.presentation.common.request.PageableFactory;
import com.example.backend_pj4.presentation.report.request.CreateReportRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Reports - Public")
@RestController
@AuthRequired
@RequiredArgsConstructor
@RequestMapping("/api/v1/reports")
public class ReportController {
    private final CreateReportUseCase write;
    private final ListMyReportsQuery list;

    @Operation(summary = "Báo cáo phim, bình luận hoặc người dùng. Quyền truy cập: Người dùng đã đăng nhập.")
    @PostMapping
    public ReportResult create(@Valid @RequestBody CreateReportRequest request,
            @AuthResultUser UserDetails principal) {
        return write.execute(new CreateReportCommand(AppUserDetails.userIdOf(principal),
                request.targetType(), request.targetId(), request.reason(), request.description()));
    }

    @Operation(summary = "Liệt kê các báo cáo của mình. Quyền truy cập: Người dùng đã đăng nhập.")
    @GetMapping("/me")
    public PageResult<ReportResult> list(@AuthResultUser UserDetails principal, 
            @ParameterObject @ModelAttribute PageQueryParamDto query) {
        return list.execute(AppUserDetails.userIdOf(principal),
                PageableFactory.create(query, ListMyReportsQuery.SORTABLE, ListMyReportsQuery.DEFAULT_SORT));
    }
}
