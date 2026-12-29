package com.example.backend_pj4.application.query.statistics;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.backend_pj4.application.dto.payment.AdminPaymentStatisticsResult;
import com.example.backend_pj4.application.port.in.payment.GetPaymentStatisticsAdminQuery;
import com.example.backend_pj4.application.port.out.StatisticsCounts;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.ReportRepository;

class GetStatisticsQueryHandlerTest {
    @Test
    void countsQualifiedViewsWithinInclusiveDateRange() {
        StatisticsCounts counts = mock(StatisticsCounts.class);
        ReportRepository reports = mock(ReportRepository.class);
        GetPaymentStatisticsAdminQuery payments = mock(GetPaymentStatisticsAdminQuery.class);
        when(payments.execute(any(), any())).thenReturn(new AdminPaymentStatisticsResult(
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, 0, 0, 0, 0, 0, 0, List.of()));
        LocalDate day = LocalDate.of(2026, 12, 14);
        var handler = new GetStatisticsQueryHandler(counts, reports, payments, Clock.systemUTC());
        handler.execute(day, day);
        verify(counts).qualifiedViews(Instant.parse("2026-12-14T00:00:00Z"), Instant.parse("2026-12-15T00:00:00Z"));
        assertThrows(CustomException.class, () -> handler.execute(day, day.minusDays(1)));
    }
}
