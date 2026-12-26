package com.example.backend_pj4.presentation.report.request;
import lombok.Getter;
import lombok.Setter;
import com.example.backend_pj4.presentation.common.request.PageQueryParamDto;
import com.example.backend_pj4.common.constants.enums.ReportStatus;
import com.example.backend_pj4.common.constants.enums.ReportTargetType;
@Getter
@Setter
public class RequestAdminReportDto extends PageQueryParamDto {
    private ReportStatus status;
    private ReportTargetType targetType;
}
