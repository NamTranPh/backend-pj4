package com.example.backend_pj4.application.dto.movie;

public record AdminMovieStatisticsResult(
        long totalMovies,
        long publishedMovies,
        long processingOrFailedMovies,
        long totalViews
) {}
