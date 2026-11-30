package com.example.backend_pj4.application.port.out;

import java.util.Optional;

import com.example.backend_pj4.application.dto.movie.FeaturedMoviesResult;

public interface FeaturedMoviesCache {

    Optional<FeaturedMoviesResult> get(int heroLimit, int trendingLimit, int topRatedLimit);

    void put(int heroLimit, int trendingLimit, int topRatedLimit, FeaturedMoviesResult value);
}
