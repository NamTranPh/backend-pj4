package com.example.backend_pj4.application.service;

import java.time.Duration;
public record PlaybackTrackingPolicy(int thresholdSeconds, Duration sessionTtl) {
    public PlaybackTrackingPolicy {
        if (thresholdSeconds < 1 || sessionTtl == null || sessionTtl.isNegative() || sessionTtl.isZero()) {
            throw new IllegalArgumentException("Invalid playback tracking policy");
        }
    }
}
