package com.example.backend_pj4.application.usecase.comment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.port.in.notification.NotifyUserUseCase;
import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;
import com.example.backend_pj4.common.constants.enums.NotificationType;

import com.example.backend_pj4.application.port.in.comment.SetCommentApprovalUseCase;
import com.example.backend_pj4.application.port.out.CommentListCache;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.Comment;
import com.example.backend_pj4.domain.repository.CommentRepository;

/**
 * Ẩn hoặc hiện lại một bình luận.
 *
 * <p>Ẩn một nút là ẩn <b>cả nhánh con</b> — không phải vì có vòng lặp nào đi xuống, mà vì cây
 * được dựng từ gốc trở xuống: nút bị ẩn rơi khỏi kết quả, con của nó thành mồ côi và không còn
 * đường nào hiện ra. Cố ý giữ như vậy, và đã ghi vào {@code fe_api.md}.
 */
@Service
public class SetCommentApprovalService implements SetCommentApprovalUseCase {

    private final CommentRepository commentRepository;
    private final CommentListCache commentListCache;
    private final NotifyUserUseCase notifyUser;

    public SetCommentApprovalService(CommentRepository commentRepository,
                                     CommentListCache commentListCache, NotifyUserUseCase notifyUser) {
        this.commentRepository = commentRepository;
        this.commentListCache = commentListCache;
        this.notifyUser = notifyUser;
    }

    @Override
    @Transactional
    public void execute(String commentId, boolean approved, String reason) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CustomException(ErrorCode.COMMENT_NOT_FOUND));

        if (!approved && (reason == null || reason.isBlank()))
            throw new CustomException(ErrorCode.BAD_REQUEST);
        if (!approved && reason.length() > 1500) throw new CustomException(ErrorCode.BAD_REQUEST);
        boolean newlyHidden = !approved && Boolean.TRUE.equals(comment.getIsApproved());
        commentRepository.save(comment.toBuilder().isApproved(approved)
                .moderationReason(approved ? null : reason.trim()).build());
        if (newlyHidden) notifyUser.execute(comment.getUserId(), NotificationType.SYSTEM,
                "Bình luận của bạn đã bị ẩn", "Admin đã ẩn bình luận của bạn. Mở Bình luận của tôi để xem lý do.",
                NotificationReferenceType.COMMENT, comment.getId());
        commentListCache.bumpVersion(comment.getMovieId());
    }
}
