package com.example.backend_pj4.presentation.payment.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestMyRefundRequest(
        @NotBlank String paymentOrderId,
        @NotBlank @Size(max = 100) String bankName,
        @NotBlank @Size(max = 150) String accountName,
        @NotBlank @Size(max = 50) String accountNumber,
        @NotBlank @Size(max = 2000) String reason) {}
