package com.example.backend_pj4.infrastructure.redis;

import java.util.Optional;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.example.backend_pj4.application.dto.movie.FeaturedMoviesResult;
import com.example.backend_pj4.application.port.out.FeaturedMoviesCache;
import com.example.backend_pj4.common.constants.enums.MovieType;
import com.example.backend_pj4.infrastructure.config.properties.CacheProperties;
import com.example.backend_pj4.infrastructure.config.properties.RedisKeyProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * Cache ba khối phim nổi bật bằng Redis, TTL ngắn để dữ liệu không lệch quá lâu.
 *
 * <p>Khoá gắn đủ ba giới hạn của request: client gọi {@code heroLimit=10} và {@code heroLimit=6}
 * phải ra hai khoá khác nhau, nếu không bản 10 phần tử sẽ trả nhầm cho yêu cầu 6.
 */
@Slf4j
@Component
public class RedisFeaturedMoviesCache implements FeaturedMoviesCache {

    private final StringRedisTemplate redisTemplate;
    private final RedisKeyProperties redisKeyProperties;
    private final CacheProperties cacheProperties;
    private final ObjectMapper objectMapper;

    public RedisFeaturedMoviesCache(StringRedisTemplate redisTemplate,
                                    RedisKeyProperties redisKeyProperties,
                                    CacheProperties cacheProperties,
                                    ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.redisKeyProperties = redisKeyProperties;
        this.cacheProperties = cacheProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<FeaturedMoviesResult> get(int heroLimit, int trendingLimit, int topRatedLimit, MovieType type) {
        try {
            String json = redisTemplate.opsForValue().get(key(heroLimit, trendingLimit, topRatedLimit, type));
            if (json == null) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(json, FeaturedMoviesResult.class));
        } catch (Exception e) {
            // Cache chỉ là tối ưu: hỏng thì đọc thẳng database (§18).
            log.warn("Doc cache phim noi bat that bai", e);
            return Optional.empty();
        }
    }

    @Override
    public void put(int heroLimit, int trendingLimit, int topRatedLimit, MovieType type, FeaturedMoviesResult value) {
        try {
            redisTemplate.opsForValue().set(
                    key(heroLimit, trendingLimit, topRatedLimit, type),
                    objectMapper.writeValueAsString(value),
                    cacheProperties.getFeaturedMoviesTtl());
        } catch (Exception e) {
            log.warn("Ghi cache phim noi bat that bai", e);
        }
    }

    private String key(int heroLimit, int trendingLimit, int topRatedLimit, MovieType type) {
        return redisKeyProperties.getPrefix() + ":movie:featured:v2:"
                + heroLimit + ":" + trendingLimit + ":" + topRatedLimit + ":"
                + (type == null ? "ALL" : type.name());
    }
}
