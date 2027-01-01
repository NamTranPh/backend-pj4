package com.example.backend_pj4.application.query.movie;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.movie.AdminMovieStatisticsResult;
import com.example.backend_pj4.application.port.in.movie.GetAdminMovieStatisticsQuery;
import com.example.backend_pj4.domain.model.MovieStatisticsSnapshot;
import com.example.backend_pj4.domain.repository.MovieRepository;

@Service
public class GetAdminMovieStatisticsQueryHandler implements GetAdminMovieStatisticsQuery {

    private final MovieRepository movieRepository;

    public GetAdminMovieStatisticsQueryHandler(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminMovieStatisticsResult execute() {
        MovieStatisticsSnapshot statistics = movieRepository.getAdminStatistics();
        return new AdminMovieStatisticsResult(
                statistics.totalMovies(),
                statistics.publishedMovies(),
                statistics.processingOrFailedMovies(),
                statistics.totalViews());
    }
}
