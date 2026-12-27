package com.example.backend_pj4.domain.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.backend_pj4.domain.model.VideoPublication;

public interface VideoPublicationRepository {
    Optional<VideoPublication> find(String rawKey);
    void save(VideoPublication publication);
    List<VideoPublication> claimable(LocalDateTime now, int limit);
    void renew(String rawKey, String attempt, LocalDateTime until);
}
