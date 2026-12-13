package com.example.backend_pj4.infrastructure.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "app.transcode")
public class TranscodeProperties {
    private String ffmpegPath;
    private String ffprobePath;
    private String encoder;
    private String nvencPreset;
    private int nvencCq;
    private String libx264Preset;
    private int parallelism;
    private int variantThreads;
}
