package com.example.backend_pj4.application.command.comment;
public record CreateCommentCommand(
        String userId,
        String movieSlug,
        String episodeId,
        String parentId,
        String content
) {
}
