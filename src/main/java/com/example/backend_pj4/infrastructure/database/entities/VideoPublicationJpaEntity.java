package com.example.backend_pj4.infrastructure.database.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import com.example.backend_pj4.domain.model.VideoPublication.State;

import lombok.Getter;

// Bảng job queue để transcoding video chạy nền, không rơi mất job khi server crash.
@Entity
@Getter
@Table(name = "video_publication", indexes = @Index(name = "idx_video_publication_queue", columnList = "state,lease_until"))
public class VideoPublicationJpaEntity {
    @Id @Column(name = "raw_key", length = 500)
    private String rawKey;
    @Column(name = "content_id", nullable = false, length = 36)
    private String contentId;
    private boolean episode;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    private State state;
    @Column(length = 36)
    private String attempt;
    @Column(name = "lease_until")
    private LocalDateTime leaseUntil;

    protected VideoPublicationJpaEntity() {}

    public VideoPublicationJpaEntity(String rawKey, String contentId, boolean episode, State state,
                                     String attempt, LocalDateTime leaseUntil) {
        this.rawKey = rawKey;
        this.contentId = contentId;
        this.episode = episode;
        this.state = state;
        this.attempt = attempt;
        this.leaseUntil = leaseUntil;
    }
}
