package com.example.backend_pj4.infrastructure.config.properties;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Data;

@Data
@ConfigurationProperties(prefix = "app.publication")
public class PublicationProperties {
    private Duration workerLease;
    private long pollMs;
}
