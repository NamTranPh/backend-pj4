package com.example.backend_pj4.application.query.movie;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.movie.FeaturedMoviesResult;
import com.example.backend_pj4.application.dto.movie.MovieResult;
import com.example.backend_pj4.application.mapper.MovieResultMapper;
import com.example.backend_pj4.application.port.in.movie.GetFeaturedMoviesQuery;
import com.example.backend_pj4.application.port.out.FeaturedMoviesCache;
import com.example.backend_pj4.common.constants.enums.MovieType;
import com.example.backend_pj4.domain.model.Movie;
import com.example.backend_pj4.domain.repository.CommentRepository;
import com.example.backend_pj4.domain.repository.MovieRepository;
import com.example.backend_pj4.domain.repository.RatingRepository;

@Service
public class GetFeaturedMoviesQueryHandler implements GetFeaturedMoviesQuery {

    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 10;

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    private final CommentRepository commentRepository;
    private final MovieResultMapper movieResultMapper;
    private final FeaturedMoviesCache featuredMoviesCache;

    public GetFeaturedMoviesQueryHandler(MovieRepository movieRepository,
                                         RatingRepository ratingRepository,
                                         CommentRepository commentRepository,
                                         MovieResultMapper movieResultMapper,
                                         FeaturedMoviesCache featuredMoviesCache) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
        this.commentRepository = commentRepository;
        this.movieResultMapper = movieResultMapper;
        this.featuredMoviesCache = featuredMoviesCache;
    }

    @Override
    @Transactional(readOnly = true)
    public FeaturedMoviesResult execute(int heroLimit, int trendingLimit, int topRatedLimit, MovieType type) {
        int hero = clamp(heroLimit);
        int trending = clamp(trendingLimit);
        int topRated = clamp(topRatedLimit);

        Optional<FeaturedMoviesResult> cached = featuredMoviesCache.get(hero, trending, topRated, type);
        if (cached.isPresent()) {
            return cached.get();
        }

        FeaturedMoviesResult result = new FeaturedMoviesResult(
                map(movieRepository.findNewestPublic(hero)),
                map(movieRepository.findTrendingPublic(trending, type)),
                map(movieRepository.findTopRatedPublic(topRated))
        );
        featuredMoviesCache.put(hero, trending, topRated, type, result);
        return result;
    }

    private List<MovieResult> map(List<Movie> movies) {
        if (movies.isEmpty()) {
            return List.of();
        }
        List<String> movieIds = movies.stream().map(Movie::getId).toList();
        Map<String, Long> ratingCounts = ratingRepository.countByMovieIds(movieIds);
        Map<String, Long> commentCounts = commentRepository.countByMovieIds(movieIds);

        return movies.stream()
                .map(m -> movieResultMapper.toResult(
                        m,
                        ratingCounts.getOrDefault(m.getId(), 0L),
                        commentCounts.getOrDefault(m.getId(), 0L)
                ))
                .toList();
    }

    private int clamp(int limit) {
        return Math.max(MIN_LIMIT, Math.min(limit, MAX_LIMIT));
    }
}
