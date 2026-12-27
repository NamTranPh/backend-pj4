package com.example.backend_pj4.application.port.out;

import java.util.Optional;

import com.example.backend_pj4.application.dto.movie.FeaturedMoviesResult;
import com.example.backend_pj4.common.constants.enums.MovieType;

public interface FeaturedMoviesCache {

    Optional<FeaturedMoviesResult> get(int heroLimit, int trendingLimit, int topRatedLimit, MovieType type);

    void put(int heroLimit, int trendingLimit, int topRatedLimit, MovieType type, FeaturedMoviesResult value);
}
