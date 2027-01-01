package com.example.backend_pj4.application.usecase.streaming;

import static org.mockito.Mockito.*;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.example.backend_pj4.application.command.history.UpdateWatchProgressCommand;
import com.example.backend_pj4.application.service.PlaybackAccessPolicy;
import com.example.backend_pj4.application.service.PlaybackTrackingPolicy;
import com.example.backend_pj4.domain.model.Episode;
import com.example.backend_pj4.domain.model.Movie;
import com.example.backend_pj4.domain.model.PlaybackSession;
import com.example.backend_pj4.domain.repository.*;

class TrackPlaybackServiceTest {
    @Test void qualifiedEpisodeCountsEpisodeAndParentMovieOnce() {
        var sessions = mock(PlaybackSessionRepository.class);
        var views = mock(PlaybackViewRepository.class);
        var movies = mock(MovieRepository.class);
        var episodes = mock(EpisodeRepository.class);
        var access = mock(PlaybackAccessPolicy.class);
        var now = Instant.parse("2026-12-31T12:00:30Z");
        var session = PlaybackSession.start("session", "user", "movie", "episode", 100, 0, now.minusSeconds(30));
        when(sessions.findByIdForUpdate("session")).thenReturn(Optional.of(session));
        when(movies.findById("movie")).thenReturn(Optional.of(Movie.builder().id("movie").isPremium(false).build()));
        when(episodes.findById("episode")).thenReturn(Optional.of(Episode.builder().id("episode").isPremium(false).build()));
        // Unique-view inserts may be duplicates; qualified sessions still count independently.
        when(views.recordMovieView("user", "movie", now)).thenReturn(false);
        when(views.recordEpisodeView("user", "episode", now)).thenReturn(false);
        when(movies.incrementViewCount("movie")).thenReturn(1);
        when(episodes.incrementViewCount("episode")).thenReturn(1);
        var service = new TrackPlaybackService(sessions, views, movies, episodes, access,
                new PlaybackTrackingPolicy(30, Duration.ofHours(1)), Clock.fixed(now, ZoneOffset.UTC));
        var command = new UpdateWatchProgressCommand("user", "movie", "episode", 30, 100, "session");

        service.progress(command);
        service.progress(command);

        verify(movies, times(1)).incrementViewCount("movie");
        verify(episodes, times(1)).incrementViewCount("episode");
    }
}
