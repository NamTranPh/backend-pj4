package com.example.backend_pj4.application.port.in.comment;

public interface DeleteCommentUseCase {
    void execute(String commentId, String userId);
}
