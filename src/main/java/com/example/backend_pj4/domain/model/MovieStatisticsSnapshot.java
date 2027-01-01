package com.example.backend_pj4.domain.model;

public record MovieStatisticsSnapshot(
        long totalMovies,
        long publishedMovies,
        long processingOrFailedMovies,
        long totalViews
) {}
