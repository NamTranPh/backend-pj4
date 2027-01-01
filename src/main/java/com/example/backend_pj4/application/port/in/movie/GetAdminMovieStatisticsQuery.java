package com.example.backend_pj4.application.port.in.movie;

import com.example.backend_pj4.application.dto.movie.AdminMovieStatisticsResult;

public interface GetAdminMovieStatisticsQuery {
    AdminMovieStatisticsResult execute();
}
