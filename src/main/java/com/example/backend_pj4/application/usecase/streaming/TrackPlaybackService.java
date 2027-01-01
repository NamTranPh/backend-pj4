package com.example.backend_pj4.application.usecase.streaming;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.command.history.UpdateWatchProgressCommand;
import com.example.backend_pj4.application.service.PlaybackAccessPolicy;
import com.example.backend_pj4.application.service.PlaybackTrackingPolicy;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.PlaybackSession;
import com.example.backend_pj4.domain.repository.PlaybackSessionRepository;
import com.example.backend_pj4.domain.repository.PlaybackViewRepository;
import com.example.backend_pj4.domain.repository.MovieRepository;
import com.example.backend_pj4.domain.repository.EpisodeRepository;

@Service
@RequiredArgsConstructor
public class TrackPlaybackService {
    private static final int UNKNOWN_DURATION_SECONDS = Integer.MAX_VALUE;
    private final PlaybackSessionRepository sessions;
    private final PlaybackViewRepository views;
    private final MovieRepository movies;
    private final EpisodeRepository episodes;
    private final PlaybackAccessPolicy access;
    private final PlaybackTrackingPolicy policy;
    private final Clock clock;

    @Transactional
    public String start(String userId, String movieId, String episodeId, Integer duration, Integer resume) {
        // Older media may not have a probed duration; use progress metadata from the player then.
        int sessionDuration = duration == null || duration < 1 ? UNKNOWN_DURATION_SECONDS : duration;
        var session = PlaybackSession.start(UUID.randomUUID().toString(), userId, movieId, episodeId,
                sessionDuration, Math.max(0, Math.min(resume == null ? 0 : resume, sessionDuration)), clock.instant());
        return sessions.save(session).getId();
    }

    @Transactional
    public void progress(UpdateWatchProgressCommand command) {
        if (command.playbackSessionId() == null || command.playbackSessionId().isBlank()) return;
        var session = sessions.findByIdForUpdate(command.playbackSessionId())
                .orElseThrow(() -> new CustomException(ErrorCode.PLAYBACK_TOKEN_INVALID));
        if (!session.getUserId().equals(command.userId()) || !session.getMovieId().equals(command.movieId())
                || !Objects.equals(session.getEpisodeId(), command.episodeId())
                || !clock.instant().isBefore(session.getStartedAt().plus(policy.sessionTtl()))) {
            throw new CustomException(ErrorCode.PLAYBACK_TOKEN_INVALID);
        }
        var movie = movies.findById(session.getMovieId())
                .orElseThrow(() -> new CustomException(ErrorCode.MOVIE_NOT_FOUND));
        boolean premium = Boolean.TRUE.equals(movie.getIsPremium());
        if (session.getEpisodeId() != null) {
            var episode = episodes.findById(session.getEpisodeId())
                    .orElseThrow(() -> new CustomException(ErrorCode.EPISODE_NOT_FOUND));
            premium |= Boolean.TRUE.equals(episode.getIsPremium());
        }
        access.check(command.userId(), premium, false);
        int threshold = session.getDurationSeconds() == UNKNOWN_DURATION_SECONDS
                ? Math.min(policy.thresholdSeconds(), command.durationSeconds())
                : policy.thresholdSeconds();
        if (session.advance(command.positionSeconds(), clock.instant(), threshold)) {
            var viewedAt = session.getCountedAt();
            views.recordMovieView(session.getUserId(), session.getMovieId(), viewedAt);
            if (movies.incrementViewCount(session.getMovieId()) != 1) {
                throw new CustomException(ErrorCode.MOVIE_NOT_FOUND);
            }
            if (session.getEpisodeId() != null) {
                views.recordEpisodeView(session.getUserId(), session.getEpisodeId(), viewedAt);
                if (episodes.incrementViewCount(session.getEpisodeId()) != 1) {
                    throw new CustomException(ErrorCode.EPISODE_NOT_FOUND);
                }
            }
        }
        sessions.save(session);
    }
}
