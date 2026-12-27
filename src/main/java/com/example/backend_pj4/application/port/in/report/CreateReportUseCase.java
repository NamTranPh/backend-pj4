package com.example.backend_pj4.application.port.in.report;
import com.example.backend_pj4.application.command.report.CreateReportCommand;
import com.example.backend_pj4.application.dto.report.ReportResult;
public interface CreateReportUseCase { ReportResult execute(CreateReportCommand command); }
