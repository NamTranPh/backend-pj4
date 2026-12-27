package com.example.backend_pj4.application.port.in.movie;

import com.example.backend_pj4.application.dto.movie.FeaturedMoviesResult;
import com.example.backend_pj4.common.constants.enums.MovieType;

public interface GetFeaturedMoviesQuery {

    FeaturedMoviesResult execute(int heroLimit, int trendingLimit, int topRatedLimit, MovieType type);
}
