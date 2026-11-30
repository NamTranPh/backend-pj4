package com.example.backend_pj4.application.port.in.movie;

import com.example.backend_pj4.application.dto.movie.FeaturedMoviesResult;

public interface GetFeaturedMoviesQuery {

    FeaturedMoviesResult execute(int heroLimit, int trendingLimit, int topRatedLimit);
}
