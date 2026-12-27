package com.example.backend_pj4.domain.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlaybackSession {
    private final String id;
    private final String userId;
    private final String movieId;
    private final String episodeId;
    private final int durationSeconds;
    private int lastPosition;
    private long watchedSeconds;
    private final Instant startedAt;
    private Instant lastHeartbeatAt;
    private Instant countedAt;

    public static PlaybackSession start(String id, String userId, String movieId, String episodeId,
            int durationSeconds, int resumePosition, Instant now) {
        return new PlaybackSession(id, userId, movieId, episodeId, durationSeconds,
                resumePosition, 0, now, now, null);
    }

    public boolean advance(int position, Instant now, int thresholdSeconds) {
        if (position < 0 || position > durationSeconds || !now.isAfter(lastHeartbeatAt)) {
            return false;
        }
        long elapsed = java.time.Duration.between(lastHeartbeatAt, now).getSeconds();
        long delta = (long) position - lastPosition;
        // Long gaps are not proof of continuous viewing. Seeking establishes a new baseline.
        if (elapsed <= 60 && delta > 0 && delta <= elapsed + 2) {
            watchedSeconds += Math.min(delta, elapsed);
        }
        lastPosition = position;
        lastHeartbeatAt = now;
        if (countedAt == null && watchedSeconds >= Math.min(thresholdSeconds, durationSeconds)) {
            countedAt = now;
            return true;
        }
        return false;
    }
}
