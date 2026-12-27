package com.example.backend_pj4.application.query.report;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.application.mapper.ReportResultMapper;
import com.example.backend_pj4.application.port.in.report.ListMyReportsQuery;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.ReportRepository;
import com.example.backend_pj4.domain.repository.filter.ReportFilter;

@Service
@RequiredArgsConstructor
public class ListMyReportsQueryHandler implements ListMyReportsQuery {
    private final ReportRepository reports;
    private final ReportResultMapper mapper;
    @Transactional(readOnly = true)
    public PageResult<ReportResult> execute(String userId, PageQuery query) {
        return reports.find(new ReportFilter(userId, null, null, null), query).map(mapper::toResult);
    }
}
