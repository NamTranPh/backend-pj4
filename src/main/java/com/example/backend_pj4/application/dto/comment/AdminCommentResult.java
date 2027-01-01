package com.example.backend_pj4.application.dto.comment;

import java.time.LocalDateTime;

/**
 * Danh sách Comment thẳng (không có cây) - Admin
 */
public record AdminCommentResult(
        String id,
        String content,
        String movieId,
        String movieTitle,
        String episodeId,
        String episodeTitle,
        String parentId,
        CommentAuthorResult author,
        boolean isApproved,
        long likeCount,
        LocalDateTime createdAt,
        LocalDateTime deletedAt,
        String deletedByUserId,
        String deletedByName,
        String deletionRootId,
        String moderationReason
) {
}
