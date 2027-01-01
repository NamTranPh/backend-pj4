package com.example.backend_pj4.presentation.payment.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectRefundRequest(@NotBlank @Size(max = 2000) String adminNote) {}
