package com.example.backend_pj4.domain.model;

import java.time.LocalDateTime;

public record VideoPublication(String rawKey, String contentId, boolean episode, State state,
                               String attempt, LocalDateTime leaseUntil) {
    public enum State { STAGED, QUEUED, RUNNING, FAILED, PUBLISHED }

    public static VideoPublication staged(String rawKey, String contentId, boolean episode) {
        return new VideoPublication(rawKey, contentId, episode, State.STAGED, null, null);
    }

    public VideoPublication queued() {
        return new VideoPublication(rawKey, contentId, episode, State.QUEUED, null, null);
    }

    public boolean claimable(LocalDateTime now) {
        return state == State.QUEUED || (state == State.RUNNING && leaseUntil.isBefore(now));
    }

    public VideoPublication running(String attempt, LocalDateTime leaseUntil) {
        return new VideoPublication(rawKey, contentId, episode, State.RUNNING, attempt, leaseUntil);
    }

    public VideoPublication finished(boolean success) {
        return new VideoPublication(rawKey, contentId, episode, success ? State.PUBLISHED : State.FAILED, attempt, null);
    }
}
