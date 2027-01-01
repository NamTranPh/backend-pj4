package com.example.backend_pj4.application.port.in.payment;

import java.time.LocalDate;

import com.example.backend_pj4.application.dto.payment.AdminRefundStatisticsResult;

public interface GetRefundStatisticsAdminQuery {
    AdminRefundStatisticsResult execute(LocalDate fromDate, LocalDate toDate);
}
