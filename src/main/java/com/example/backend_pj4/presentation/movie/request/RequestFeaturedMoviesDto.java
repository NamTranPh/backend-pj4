package com.example.backend_pj4.presentation.movie.request;

import org.springdoc.core.annotations.ParameterObject;

import com.example.backend_pj4.common.constants.enums.MovieType;
import com.example.backend_pj4.presentation.common.request.PageQueryParamDto;

import io.swagger.v3.oas.annotations.Parameter;

@ParameterObject
public class RequestFeaturedMoviesDto extends PageQueryParamDto {

    private Integer heroLimit = 10;
    private Integer trendingLimit = 10;
    private Integer topRatedLimit = 10;

    @Parameter(description = "Lọc khối phim xu hướng theo phim")
    private MovieType type;

    public Integer getHeroLimit() {
        return heroLimit;
    }

    public void setHeroLimit(Integer heroLimit) {
        this.heroLimit = heroLimit;
    }

    public Integer getTrendingLimit() {
        return trendingLimit;
    }

    public void setTrendingLimit(Integer trendingLimit) {
        this.trendingLimit = trendingLimit;
    }

    public Integer getTopRatedLimit() {
        return topRatedLimit;
    }

    public void setTopRatedLimit(Integer topRatedLimit) {
        this.topRatedLimit = topRatedLimit;
    }

    public MovieType getType() {
        return type;
    }

    public void setType(MovieType type) {
        this.type = type;
    }
}
