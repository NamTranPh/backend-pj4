package com.example.backend_pj4.infrastructure.database.adapters;

import java.time.Instant;

import org.springframework.stereotype.Repository;

import com.example.backend_pj4.application.port.out.StatisticsCounts;
import com.example.backend_pj4.common.constants.enums.UserRole;
import com.example.backend_pj4.infrastructure.database.repositories.EpisodeJpaRepository;
import com.example.backend_pj4.infrastructure.database.repositories.MovieJpaRepository;
import com.example.backend_pj4.infrastructure.database.repositories.PlaybackViewJpaRepository;
import com.example.backend_pj4.infrastructure.database.repositories.UserJpaRepository;

@Repository
public class JpaStatisticsCounts implements StatisticsCounts {
    private final UserJpaRepository users;
    private final MovieJpaRepository movies;
    private final EpisodeJpaRepository episodes;
    private final PlaybackViewJpaRepository playbackViews;

    public JpaStatisticsCounts(UserJpaRepository users, MovieJpaRepository movies,
                              EpisodeJpaRepository episodes, PlaybackViewJpaRepository playbackViews) {
        this.users = users;
        this.movies = movies;
        this.episodes = episodes;
        this.playbackViews = playbackViews;
    }
    public long users() { return users.countByRole(UserRole.USER); }
    public long movies() { return movies.count(); }
    public long episodes() { return episodes.count(); }
    public long qualifiedViews(Instant from, Instant toExclusive) {
        return playbackViews.countByContentTypeAndViewedAtGreaterThanEqualAndViewedAtLessThan(
                "MOVIE", from, toExclusive);
    }
}
