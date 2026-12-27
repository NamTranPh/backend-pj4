package com.example.backend_pj4.application.port.in.report;

import java.util.Set;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.filter.ReportFilter;

public interface ListReportsAdminQuery {
    Set<String> SORTABLE = Set.of("createdAt", "status");
    String DEFAULT_SORT = "createdAt";
    PageResult<ReportResult> execute(ReportFilter filter, PageQuery query);
}
