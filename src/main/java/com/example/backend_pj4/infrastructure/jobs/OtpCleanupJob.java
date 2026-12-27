package com.example.backend_pj4.infrastructure.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.backend_pj4.domain.repository.OtpVerificationRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Dọn OTP đã hết hạn.
 * <p>Lịch mặc định là 03:00; có thể thay đổi qua
 * {@code app.jobs.otp-cleanup-cron}.
 */
@Slf4j
@Component
public class OtpCleanupJob {

    private final OtpVerificationRepository otpVerificationRepository;

    public OtpCleanupJob(OtpVerificationRepository otpVerificationRepository) {
        this.otpVerificationRepository = otpVerificationRepository;
    }

    @Scheduled(cron = "${app.jobs.otp-cleanup-cron}")
    public void cleanupExpiredOtp() {
        try {
            int deleted = otpVerificationRepository.deleteExpired();
            if (deleted > 0) {
                log.info("Đã xoá {} OTP hết hạn", deleted);
            }
        } catch (Exception e) {
            log.error("Dọn OTP hết hạn thất bại", e);
        }
    }
}
