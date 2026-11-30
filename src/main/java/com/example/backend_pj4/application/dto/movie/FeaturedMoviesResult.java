package com.example.backend_pj4.application.dto.movie;

import java.util.List;

/**
 * Ba khối phim nổi bật cho trang chủ.
 *
 * <ul>
 *   <li>{@code hero}: phim mới nhất (createdAt desc) cho banner lớn.</li>
 *   <li>{@code trending}: phim thịnh hành, xếp theo {@code rating * ln(viewCount + 1)}.</li>
 *   <li>{@code topRated}: phim điểm đánh giá cao nhất.</li>
 * </ul>
 */
public record FeaturedMoviesResult(
        List<MovieResult> hero,
        List<MovieResult> trending,
        List<MovieResult> topRated
) {
}
