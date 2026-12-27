package com.example.backend_pj4.presentation.statistics;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend_pj4.application.dto.statistics.StatisticsResult;
import com.example.backend_pj4.application.port.in.statistics.GetStatisticsQuery;
import com.example.backend_pj4.presentation.statistics.request.StatisticsDateQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Statistics - Admin")
@RestController
@RequestMapping("/api/v1/admin/statistics")
public class StatisticsController {
    private final GetStatisticsQuery statistics;
    public StatisticsController(GetStatisticsQuery statistics) { this.statistics = statistics; }
    @Operation(summary = "Lấy số liệu thống kê tổng quan theo khoảng ngày. Quyền truy cập: ADMIN.")
    @GetMapping
    public StatisticsResult get(@ParameterObject @ModelAttribute StatisticsDateQuery query) {
        return statistics.execute(query.getFromDate(), query.getToDate());
    }
}
