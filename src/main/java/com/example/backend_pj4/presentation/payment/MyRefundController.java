package com.example.backend_pj4.presentation.payment;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.backend_pj4.application.dto.payment.PaymentRefundResult;
import com.example.backend_pj4.application.port.in.payment.ListMyRefundsQuery;
import com.example.backend_pj4.application.port.in.payment.RequestMyRefundUseCase;
import com.example.backend_pj4.common.annotation.AuthRequired;
import com.example.backend_pj4.common.annotation.AuthResultUser;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.infrastructure.security.AppUserDetails;
import com.example.backend_pj4.presentation.common.request.PageQueryParamDto;
import com.example.backend_pj4.presentation.common.request.PageableFactory;
import com.example.backend_pj4.presentation.payment.request.RequestMyRefundRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Refund - User")
@AuthRequired
@RestController
@RequestMapping("/api/v1/me/refunds")
public class MyRefundController {
    private final RequestMyRefundUseCase request;
    private final ListMyRefundsQuery query;
    public MyRefundController(RequestMyRefundUseCase request, ListMyRefundsQuery query) {
        this.request = request;
        this.query = query;
    }

    @Operation(summary = "Tạo yêu cầu hoàn tiền toàn phần. Quyền truy cập: Người dùng đã đăng nhập.")
    @PostMapping
    public ResponseEntity<PaymentRefundResult> create(@AuthResultUser UserDetails principal,
                                                       @Valid @RequestBody RequestMyRefundRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(request.execute(
                AppUserDetails.userIdOf(principal), body.paymentOrderId(), body.bankName(),
                body.accountName(), body.accountNumber(), body.reason()));
    }

    @Operation(summary = "Lấy danh sách yêu cầu hoàn tiền của tôi. Quyền truy cập: Người dùng đã đăng nhập.")
    @GetMapping
    public PageResult<PaymentRefundResult> list(@AuthResultUser UserDetails principal,
                                                 @ParameterObject @ModelAttribute PageQueryParamDto params) {
        return query.execute(AppUserDetails.userIdOf(principal), PageableFactory.create(params, "createdAt"));
    }

    @Operation(summary = "Xem chi tiết yêu cầu hoàn tiền của tôi. Quyền truy cập: Người dùng đã đăng nhập.")
    @GetMapping("/{id}")
    public PaymentRefundResult detail(@AuthResultUser UserDetails principal, @PathVariable String id) {
        return query.getById(AppUserDetails.userIdOf(principal), id);
    }
}
