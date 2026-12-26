package com.example.backend_pj4.infrastructure.database.adapters;

import java.time.Instant;
import org.springframework.stereotype.Repository;
import com.example.backend_pj4.application.port.out.StatisticsCounts;
import com.example.backend_pj4.infrastructure.database.repositories.*;

@Repository
public class JpaStatisticsCounts implements StatisticsCounts {
    private final UserJpaRepository users;
    private final MovieJpaRepository movies;
    private final EpisodeJpaRepository episodes;
    private final PlaybackSessionJpaRepository sessions;

    public JpaStatisticsCounts(UserJpaRepository users, MovieJpaRepository movies,
                              EpisodeJpaRepository episodes, PlaybackSessionJpaRepository sessions) {
        this.users = users;
        this.movies = movies;
        this.episodes = episodes;
        this.sessions = sessions;
    }
    public long users() { return users.count(); }
    public long movies() { return movies.count(); }
    public long episodes() { return episodes.count(); }
    public long qualifiedViews(Instant from, Instant toExclusive) {
        return sessions.countByCountedAtGreaterThanEqualAndCountedAtLessThan(from, toExclusive);
    }
}
