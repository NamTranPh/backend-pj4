package com.example.backend_pj4.application.query.report;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.application.mapper.ReportResultMapper;
import com.example.backend_pj4.application.port.in.report.ListReportsAdminQuery;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.ReportRepository;
import com.example.backend_pj4.domain.repository.filter.ReportFilter;
import com.example.backend_pj4.domain.repository.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.example.backend_pj4.domain.model.Report;

@Service
public class ListReportsAdminQueryHandler implements ListReportsAdminQuery {
    private final ReportRepository reports;
    private final ReportResultMapper mapper;
    private final UserRepository users;

    public ListReportsAdminQueryHandler(ReportRepository reports, ReportResultMapper mapper, UserRepository users) {
        this.reports = reports;
        this.mapper = mapper;
        this.users = users;
    }
    @Transactional(readOnly = true)
    public PageResult<ReportResult> execute(ReportFilter filter, PageQuery query) {
        var page = reports.find(filter, query);
        List<String> reporterIds = page.items().stream().map(Report::getReporterId).distinct().toList();
        Map<String, com.example.backend_pj4.domain.model.User> reporters = users.findByIds(reporterIds).stream()
                .collect(Collectors.toMap(com.example.backend_pj4.domain.model.User::getId, Function.identity()));
        return page.map(report -> mapper.toResult(report, reporters.get(report.getReporterId())));
    }
}
