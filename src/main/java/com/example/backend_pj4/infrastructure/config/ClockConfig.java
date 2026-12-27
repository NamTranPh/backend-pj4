package com.example.backend_pj4.infrastructure.config;
import java.time.Clock;
import org.springframework.context.annotation.*;
@Configuration
public class ClockConfig {
    @Bean
    public com.example.backend_pj4.application.service.PlaybackTrackingPolicy playbackTrackingPolicy(
            com.example.backend_pj4.infrastructure.config.properties.PlaybackProperties properties) {
        return new com.example.backend_pj4.application.service.PlaybackTrackingPolicy(
                properties.getViewThresholdSeconds(), properties.getSessionTtl());
    }
    @Bean public Clock clock() { return Clock.systemUTC(); }
}
