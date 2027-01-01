package com.example.backend_pj4.domain.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.common.constants.enums.MovieType;
import com.example.backend_pj4.domain.model.Movie;
import com.example.backend_pj4.domain.model.MovieStatisticsSnapshot;
import com.example.backend_pj4.domain.repository.filter.MovieFilter;

public interface MovieRepository {
    int incrementViewCount(String id);
    MovieStatisticsSnapshot getAdminStatistics();
    Movie save(Movie movie);
    PageResult<Movie> find(MovieFilter filter, PageQuery query);
    Optional<Movie> findById(String id);
    Optional<Movie> lockById(String id);
    List<Movie> findByIds(Collection<String> ids);
    Optional<Movie> findBySlug(String slug);
    boolean existsBySlug(String slug);
    /** Lấy cả phim đã soft-delete - Admin */
    Optional<Movie> findByIdIncludingDeleted(String id);
    void softDeleteEpisodesByMovieId(String movieId);
    void restoreEpisodesByMovieId(String movieId);
    List<Movie> findRelatedMovies(String currentMovieId, List<String> genreIds, int limit);
    /** Phim mới nhất, dùng cho trang chủ. */
    List<Movie> findNewestPublic(int limit);
    /** Phim thịnh hành theo điểm rating * ln(viewCount + 1). */
    List<Movie> findTrendingPublic(int limit, MovieType type);
    /** Phim điểm đánh giá cao nhất. */
    List<Movie> findTopRatedPublic(int limit);
    void deleteById(String id);
    List<Movie> findStuckProcessingMovies(LocalDateTime threshold);
}
