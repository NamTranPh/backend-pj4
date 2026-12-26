package com.example.backend_pj4.presentation.membership.request;

import com.example.backend_pj4.presentation.common.request.PageQueryParamDto;
import io.swagger.v3.oas.annotations.Parameter;

public class RequestAdminMembershipPlanDto extends PageQueryParamDto {

    @Parameter(description = "Lọc gói theo trạng thái hiển thị")
    private Boolean isActive;

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
