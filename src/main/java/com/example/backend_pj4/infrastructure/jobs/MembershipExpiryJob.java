package com.example.backend_pj4.infrastructure.jobs;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.example.backend_pj4.application.port.in.membership.ExpireMembershipsUseCase;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MembershipExpiryJob {
    private final ExpireMembershipsUseCase expiry;
    private final Clock clock;

    public MembershipExpiryJob(ExpireMembershipsUseCase expiry, Clock clock) {
        this.expiry = expiry;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.membership.expiry-cron}")
    public void expire() {
        int updated = expiry.execute(LocalDate.now(clock));
        if (updated > 0) log.info("Expired {} memberships", updated);
    }
}
