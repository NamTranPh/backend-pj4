package com.example.backend_pj4.infrastructure.database.seeders;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.infrastructure.database.repositories.PlaybackViewJpaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlaybackViewDataSeeder implements CommandLineRunner {

    private final PlaybackViewJpaRepository playbackViewRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (playbackViewRepository.count() > 0) {
            return;
        }

        int movieViews = playbackViewRepository.backfillMovieViewsFromCountedSessions();
        int episodeViews = playbackViewRepository.backfillEpisodeViewsFromCountedSessions();
        if (movieViews == 0 && episodeViews == 0) {
            return;
        }

        playbackViewRepository.deduplicateLegacyMovieViewCounts();
        playbackViewRepository.deduplicateLegacyEpisodeViewCounts();
        log.info("Backfilled unique playback views: {} movie viewers and {} episode viewers",
                movieViews, episodeViews);
    }
}
