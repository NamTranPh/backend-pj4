package com.example.backend_pj4.infrastructure.database.entities;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "playback_view", uniqueConstraints = {
        @UniqueConstraint(name = "uk_playback_view_user_content", columnNames = {"user_id", "content_type", "content_id"})
}, indexes = {
        @Index(name = "idx_playback_view_type_viewed", columnList = "content_type, viewed_at")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlaybackViewJpaEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "user_id", length = 255, nullable = false)
    private String userId;

    @Column(name = "content_type", length = 20, nullable = false)
    private String contentType;

    @Column(name = "content_id", length = 255, nullable = false)
    private String contentId;

    @Column(name = "viewed_at", nullable = false)
    private Instant viewedAt;

    public PlaybackViewJpaEntity(String id, String userId, String contentType, String contentId, Instant viewedAt) {
        this.id = id;
        this.userId = userId;
        this.contentType = contentType;
        this.contentId = contentId;
        this.viewedAt = viewedAt;
    }
}
