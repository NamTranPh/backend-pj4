package com.example.backend_pj4.application.port.in.membership;

import java.time.LocalDate;

public interface ExpireMembershipsUseCase {
    int execute(LocalDate today);
}
