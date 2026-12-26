package com.example.backend_pj4.application.query.statistics;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.dto.statistics.StatisticsResult;
import com.example.backend_pj4.application.port.in.statistics.GetStatisticsQuery;
import com.example.backend_pj4.application.port.in.payment.GetPaymentStatisticsAdminQuery;
import com.example.backend_pj4.application.port.out.StatisticsCounts;
import com.example.backend_pj4.common.constants.enums.ReportStatus;
import com.example.backend_pj4.domain.repository.ReportRepository;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;

@Service
public class GetStatisticsQueryHandler implements GetStatisticsQuery {
    private final StatisticsCounts counts;
    private final ReportRepository reports;
    private final GetPaymentStatisticsAdminQuery payments;
    private final Clock clock;

    public GetStatisticsQueryHandler(StatisticsCounts counts, ReportRepository reports,
                                         GetPaymentStatisticsAdminQuery payments, Clock clock) {
        this.counts = counts;
        this.reports = reports;
        this.payments = payments;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public StatisticsResult execute(LocalDate fromDate, LocalDate toDate) {
        LocalDate end = toDate == null ? LocalDate.now(clock) : toDate;
        LocalDate start = fromDate == null ? end.minusDays(30) : fromDate;
        if (start.isAfter(end)) throw new CustomException(ErrorCode.BAD_REQUEST);
        var revenue = payments.execute(start, end);
        return new StatisticsResult(counts.users(), counts.movies(), counts.episodes(),
                reports.countByStatus(ReportStatus.PENDING),
                counts.qualifiedViews(start.atStartOfDay(clock.getZone()).toInstant(),
                        end.plusDays(1).atStartOfDay(clock.getZone()).toInstant()), revenue.netRevenue());
    }
}
