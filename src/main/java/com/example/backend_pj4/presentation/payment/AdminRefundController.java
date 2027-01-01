package com.example.backend_pj4.presentation.payment;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend_pj4.application.dto.payment.AdminRefundStatisticsResult;
import com.example.backend_pj4.application.dto.payment.PaymentRefundResult;
import com.example.backend_pj4.application.port.in.payment.GetRefundStatisticsAdminQuery;
import com.example.backend_pj4.application.port.in.payment.ListRefundsAdminQuery;
import com.example.backend_pj4.application.port.in.payment.ProcessRefundUseCase;
import com.example.backend_pj4.application.port.in.payment.RejectRefundUseCase;
import com.example.backend_pj4.common.annotation.AuthRequired;
import com.example.backend_pj4.common.annotation.AuthResultUser;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.infrastructure.security.AppUserDetails;
import com.example.backend_pj4.presentation.common.request.PageableFactory;
import com.example.backend_pj4.presentation.payment.request.ProcessRefundRequest;
import com.example.backend_pj4.presentation.payment.request.RequestAdminRefundDto;
import com.example.backend_pj4.presentation.payment.request.RejectRefundRequest;
import com.example.backend_pj4.presentation.payment.request.RefundStatisticsQuery;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Refunds - Admin")
@AuthRequired
@RestController
@RequestMapping("/api/v1/admin/refunds")
public class AdminRefundController {

    private final ListRefundsAdminQuery listRefundsAdminQuery;
    private final GetRefundStatisticsAdminQuery getRefundStatisticsAdminQuery;
    private final ProcessRefundUseCase processRefundUseCase;
    private final RejectRefundUseCase rejectRefundUseCase;

    public AdminRefundController(
            ListRefundsAdminQuery listRefundsAdminQuery,
            GetRefundStatisticsAdminQuery getRefundStatisticsAdminQuery,
            ProcessRefundUseCase processRefundUseCase,
            RejectRefundUseCase rejectRefundUseCase
    ) {
        this.listRefundsAdminQuery = listRefundsAdminQuery;
        this.getRefundStatisticsAdminQuery = getRefundStatisticsAdminQuery;
        this.processRefundUseCase = processRefundUseCase;
        this.rejectRefundUseCase = rejectRefundUseCase;
    }

    @Operation(summary = "Lấy thống kê yêu cầu hoàn tiền trong toàn hệ thống hoặc khoảng ngày đã chọn. Quyền truy cập: ADMIN.")
    @GetMapping("/statistics")
    public AdminRefundStatisticsResult statistics(
            @ParameterObject @ModelAttribute RefundStatisticsQuery query) {
        return getRefundStatisticsAdminQuery.execute(query.getFromDate(), query.getToDate());
    }

    @Operation(summary = "Lấy danh sách yêu cầu hoàn tiền (phân trang và lọc đa tiêu chí). Quyền truy cập: ADMIN.")
    @GetMapping
    public PageResult<PaymentRefundResult> list(
            @ParameterObject @ModelAttribute RequestAdminRefundDto query
    ) {
        return listRefundsAdminQuery.execute(
                query.toFilter(),
                PageableFactory.create(query, ListRefundsAdminQuery.SORTABLE, ListRefundsAdminQuery.DEFAULT_SORT)
        );
    }

    @Operation(summary = "Xem chi tiết đơn yêu cầu hoàn tiền. Quyền truy cập: ADMIN.")
    @GetMapping("/{id}")
    public PaymentRefundResult detail(@PathVariable String id) {
        return listRefundsAdminQuery.getById(id);
    }

    @Operation(summary = "Xác nhận xử lý hoàn tiền thành công (đã chuyển tiền xong, thu hồi VIP). Quyền truy cập: ADMIN.")
    @PostMapping("/{id}/process")
    public ResponseEntity<PaymentRefundResult> processRefund(
            @PathVariable String id,
            @Valid @RequestBody ProcessRefundRequest request,
            @AuthResultUser UserDetails userDetails
    ) {
        String adminId = userDetails != null ? AppUserDetails.userIdOf(userDetails) : null;
        PaymentRefundResult result = processRefundUseCase.execute(
                id,
                request.refundTransactionCode(),
                request.adminNote(),
                adminId
        );
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Từ chối yêu cầu hoàn tiền. Quyền truy cập: ADMIN.")
    @PostMapping("/{id}/reject")
    public ResponseEntity<PaymentRefundResult> rejectRefund(@PathVariable String id,
            @Valid @RequestBody RejectRefundRequest request, @AuthResultUser UserDetails userDetails) {
        return ResponseEntity.ok(rejectRefundUseCase.reject(id, request.adminNote(), AppUserDetails.userIdOf(userDetails)));
    }
}
