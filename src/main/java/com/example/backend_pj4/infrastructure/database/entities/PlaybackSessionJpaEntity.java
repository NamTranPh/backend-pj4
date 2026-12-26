package com.example.backend_pj4.infrastructure.database.entities;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@Entity
@Table(name = "playback_session", indexes = {
        @Index(name = "idx_playback_counted_at", columnList = "counted_at"),
        @Index(name = "idx_playback_user_started", columnList = "user_id, started_at")
})
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlaybackSessionJpaEntity {
    @Id
    @Column(name = "id", length = 255, nullable = false)
    private String id;

    @Column(name = "user_id", length = 255, nullable = false)
    private String userId;

    @Column(name = "movie_id", length = 255, nullable = false)
    private String movieId;

    @Column(name = "episode_id", length = 255)
    private String episodeId;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    @Column(name = "last_position", nullable = false)
    private int lastPosition;

    @Column(name = "watched_seconds", nullable = false)
    private long watchedSeconds;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "last_heartbeat_at", nullable = false)
    private Instant lastHeartbeatAt;

    @Column(name = "counted_at")
    private Instant countedAt;
}
