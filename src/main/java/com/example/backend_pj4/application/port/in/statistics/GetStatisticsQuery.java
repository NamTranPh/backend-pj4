package com.example.backend_pj4.application.port.in.statistics;

import java.time.LocalDate;
import com.example.backend_pj4.application.dto.statistics.StatisticsResult;

public interface GetStatisticsQuery {
    StatisticsResult execute(LocalDate fromDate, LocalDate toDate);
}
