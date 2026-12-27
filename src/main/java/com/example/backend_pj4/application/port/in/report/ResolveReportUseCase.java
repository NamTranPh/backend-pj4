package com.example.backend_pj4.application.port.in.report;
import com.example.backend_pj4.application.command.report.ResolveReportCommand;
import com.example.backend_pj4.application.dto.report.ReportResult;
public interface ResolveReportUseCase { ReportResult execute(ResolveReportCommand command); }
