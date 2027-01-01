package com.example.backend_pj4.infrastructure.redis;

import java.util.Optional;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.example.backend_pj4.application.dto.comment.CommentResult;
import com.example.backend_pj4.application.port.out.CommentListCache;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.filter.CommentFilter;
import com.example.backend_pj4.infrastructure.config.properties.CacheProperties;
import com.example.backend_pj4.infrastructure.config.properties.RedisKeyProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RedisCommentListCache implements CommentListCache {

    private static final TypeReference<PageResult<CommentResult>> PAGE_TYPE = new TypeReference<>() {
    };

    private final StringRedisTemplate redisTemplate;
    private final RedisKeyProperties redisKeyProperties;
    private final CacheProperties cacheProperties;
    private final ObjectMapper objectMapper;

    public RedisCommentListCache(StringRedisTemplate redisTemplate,
                                 RedisKeyProperties redisKeyProperties,
                                 CacheProperties cacheProperties,
                                 ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.redisKeyProperties = redisKeyProperties;
        this.cacheProperties = cacheProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<PageResult<CommentResult>> get(CommentFilter filter, PageQuery query) {
        try {
            String json = redisTemplate.opsForValue().get(listKey(filter, query));
            if (json == null) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(json, PAGE_TYPE));
        } catch (Exception e) {
            log.warn("Doc cache binh luan that bai movieId={}", filter.movieId(), e);
            return Optional.empty();
        }
    }

    @Override
    public void put(CommentFilter filter, PageQuery query, PageResult<CommentResult> value) {
        try {
            redisTemplate.opsForValue().set(
                    listKey(filter, query),
                    objectMapper.writeValueAsString(value),
                    cacheProperties.getCommentListTtl());
        } catch (Exception e) {
            log.warn("Ghi cache binh luan that bai movieId={}", filter.movieId(), e);
        }
    }

    @Override
    public void bumpVersion(String movieId) {
        if (movieId == null) {
            return;
        }
        try {
            redisTemplate.opsForValue().increment(versionKey(movieId));
        } catch (Exception e) {
            log.warn("Tang version cache binh luan that bai movieId={}", movieId, e);
        }
    }

    private String versionKey(String movieId) {
        return redisKeyProperties.getPrefix() + ":comment:ver:v1:" + movieId;
    }

    private String currentVersion(String movieId) {
        try {
            String version = redisTemplate.opsForValue().get(versionKey(movieId));
            return version != null ? version : "0";
        } catch (Exception e) {
            log.warn("Doc version cache binh luan that bai movieId={}", movieId, e);
            return "0";
        }
    }

    private String listKey(CommentFilter filter, PageQuery query) {
        String episode = filter.episodeId() == null ? "_" : filter.episodeId();
        return redisKeyProperties.getPrefix() + ":comment:list:v1:"
                + filter.movieId() + ":"
                + currentVersion(filter.movieId()) + ":"
                + episode + ":"
                + query.page() + ":"
                + query.size() + ":"
                + query.sortBy() + ":"
                + query.direction();
    }
}
