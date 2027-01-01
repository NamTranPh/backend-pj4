package com.example.backend_pj4.application.query.report;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.dto.report.ReportResult;
import com.example.backend_pj4.application.mapper.ReportResultMapper;
import com.example.backend_pj4.application.port.in.report.GetAdminReportQuery;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.ReportRepository;

@Service
public class GetAdminReportQueryHandler implements GetAdminReportQuery {
    private final ReportRepository reports;
    private final ReportResultMapper mapper;
    public GetAdminReportQueryHandler(ReportRepository reports, ReportResultMapper mapper) {
        this.reports = reports;
        this.mapper = mapper;
    }
    @Transactional(readOnly = true)
    public ReportResult execute(String id) {
        return mapper.toResult(reports.findById(id).orElseThrow(() -> new CustomException(ErrorCode.RESOURCE_NOT_FOUND)));
    }
}
