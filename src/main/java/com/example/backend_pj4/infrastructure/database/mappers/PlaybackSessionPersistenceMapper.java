package com.example.backend_pj4.infrastructure.database.mappers;

import org.springframework.stereotype.Component;
import com.example.backend_pj4.domain.model.PlaybackSession;
import com.example.backend_pj4.infrastructure.database.entities.PlaybackSessionJpaEntity;

@Component
public class PlaybackSessionPersistenceMapper {
    public PlaybackSession toDomain(PlaybackSessionJpaEntity s) {
        return new PlaybackSession(s.getId(), s.getUserId(), s.getMovieId(), s.getEpisodeId(), s.getDurationSeconds(),
                s.getLastPosition(), s.getWatchedSeconds(), s.getStartedAt(), s.getLastHeartbeatAt(), s.getCountedAt());
    }
    public PlaybackSessionJpaEntity toEntity(PlaybackSession s) {
        return new PlaybackSessionJpaEntity(s.getId(), s.getUserId(), s.getMovieId(), s.getEpisodeId(), s.getDurationSeconds(),
                s.getLastPosition(), s.getWatchedSeconds(), s.getStartedAt(), s.getLastHeartbeatAt(), s.getCountedAt());
    }
}
