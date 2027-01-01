// Enum định nghĩa danh sách các mã lỗi nghiệp vụ và hệ thống, thông điệp tương ứng cùng HTTP Status.
package com.example.backend_pj4.common.constants;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public enum ErrorCode {

    REPORT_ALREADY_OPEN("An open report already exists for this target.", HttpStatus.CONFLICT),
    REPORT_NOT_FOUND("Report not found.", HttpStatus.NOT_FOUND),
    REPORT_INVALID_TRANSITION("Report status transition is not allowed.", HttpStatus.CONFLICT),

    // ===== AUTH =====
    USERNAME_REQUIRED("Username is required.", HttpStatus.BAD_REQUEST),
    PASSWORD_REQUIRED("Password is required.", HttpStatus.BAD_REQUEST),
    PASSWORD_INCORRECT("Password is incorrect.", HttpStatus.UNAUTHORIZED),
    ACCESS_TOKEN_INVALID_OR_EXPIRED("Access token is invalid or expired.", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID_OR_EXPIRED("Refresh token is invalid or expired.", HttpStatus.UNAUTHORIZED),
    PHONE_NOT_FOUND("Phone is not found.", HttpStatus.NOT_FOUND),
    USER_NOT_FOUND("User is not found.", HttpStatus.NOT_FOUND),
    OLD_PASSWORD_REQUIRED("Old password is required.", HttpStatus.BAD_REQUEST),
    NEW_PASSWORD_REQUIRED("New password is required.", HttpStatus.BAD_REQUEST),
    OLD_PASSWORD_INCORRECT("Old password is incorrect.", HttpStatus.UNAUTHORIZED),
    NEW_PASSWORD_SAME_AS_OLD("New password must be different old password.", HttpStatus.BAD_REQUEST),
    PASSWORD_TOO_SHORT("Password is too short.", HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_EXISTS("Email already exists.", HttpStatus.CONFLICT),
    EMAIL_NOT_VERIFIED("Email is not verified.", HttpStatus.FORBIDDEN),
    ACCOUNT_NOT_ACTIVE("Account is not active.", HttpStatus.FORBIDDEN),
    ACCOUNT_BANNED("Account has been banned.", HttpStatus.FORBIDDEN),
    ACCOUNT_TEMPORARILY_LOCKED("Account is temporarily locked due to too many failed attempts.", HttpStatus.TOO_MANY_REQUESTS),
    OTP_INVALID("OTP code is invalid.", HttpStatus.BAD_REQUEST),
    OTP_EXPIRED("OTP code has expired.", HttpStatus.BAD_REQUEST),
    OTP_MAX_ATTEMPTS_EXCEEDED("Too many OTP verification attempts.", HttpStatus.TOO_MANY_REQUESTS),
    OTP_RESEND_TOO_SOON("Please wait before requesting a new OTP.", HttpStatus.TOO_MANY_REQUESTS),
    REFRESH_TOKEN_REVOKED("Refresh token has been revoked.", HttpStatus.UNAUTHORIZED),
    ADMIN_ROLE_REQUIRED("Admin role is required.", HttpStatus.FORBIDDEN),

    // ===== GENRE =====
    GENRE_NOT_FOUND("Genre not found.", HttpStatus.NOT_FOUND),
    GENRE_NAME_ALREADY_EXISTS("Genre name already exists.", HttpStatus.CONFLICT),

    // ===== ACTOR =====
    ACTOR_NOT_FOUND("Actor not found.", HttpStatus.NOT_FOUND),
    INVALID_ACTOR_IDS("One or more actor IDs are invalid.", HttpStatus.BAD_REQUEST),

    // ===== MOVIE =====
    MOVIE_NOT_FOUND("Movie not found.", HttpStatus.NOT_FOUND),
    MOVIE_NOT_SERIES("Movie is not a series type.", HttpStatus.BAD_REQUEST),
    MOVIE_ALREADY_DELETED("Movie is already deleted.", HttpStatus.BAD_REQUEST),
    MOVIE_NOT_DELETED("Movie is not deleted, cannot restore.", HttpStatus.BAD_REQUEST),
    INVALID_GENRE_IDS("One or more genre IDs are invalid.", HttpStatus.BAD_REQUEST),
    INVALID_STATUS_TRANSITION("Cannot set this status directly. Use the publish endpoint.", HttpStatus.BAD_REQUEST),
    MOVIE_ALREADY_PROCESSING("Movie is already being processed.", HttpStatus.CONFLICT),
    MOVIE_NO_VIDEO("Movie has no uploaded video.", HttpStatus.BAD_REQUEST),
    MOVIE_NO_READY_EPISODES("Series has no episodes ready for playback.", HttpStatus.BAD_REQUEST),
    EPISODE_ALREADY_PROCESSING("Episode is already being processed.", HttpStatus.CONFLICT),
    EPISODE_NO_VIDEO("Episode has no uploaded video.", HttpStatus.BAD_REQUEST),

    // ===== VIDEO UPLOAD =====
    UPLOAD_SESSION_NOT_FOUND("Upload session not found.", HttpStatus.NOT_FOUND),
    UPLOAD_SESSION_EXPIRED("Upload session has expired.", HttpStatus.BAD_REQUEST),
    UPLOAD_INVALID_FILE_SIZE("File size is invalid.", HttpStatus.BAD_REQUEST),
    UPLOAD_INVALID_PART("Invalid upload part number, size or ETag.", HttpStatus.BAD_REQUEST),
    UPLOAD_MISSING_PARTS("Some parts are missing.", HttpStatus.BAD_REQUEST),
    UPLOAD_ALREADY_COMPLETED("Upload is already completed.", HttpStatus.CONFLICT),

    // ===== EPISODE =====
    EPISODE_NOT_FOUND("Episode not found.", HttpStatus.NOT_FOUND),
    EPISODE_NUMBER_ALREADY_EXISTS("Episode number already exists for this movie.", HttpStatus.CONFLICT),

    // ===== FAVORITE =====
    FAVORITE_ALREADY_EXISTS("Favorite already exists.", HttpStatus.CONFLICT),
    FAVORITE_NOT_FOUND("Favorite not found.", HttpStatus.NOT_FOUND),

    // ===== COMMENT =====
    COMMENT_NOT_FOUND("Comment not found.", HttpStatus.NOT_FOUND),
    COMMENT_NOT_OWNED("You can only modify your own comment.", HttpStatus.FORBIDDEN),
    COMMENT_PARENT_NOT_FOUND("Parent comment not found.", HttpStatus.NOT_FOUND),
    COMMENT_PARENT_MISMATCH("Parent comment belongs to a different movie or episode.", HttpStatus.BAD_REQUEST),
    COMMENT_ALREADY_LIKED("Comment already liked.", HttpStatus.CONFLICT),
    COMMENT_LIKE_NOT_FOUND("Comment like not found.", HttpStatus.NOT_FOUND),

    // ===== RATING =====
    RATING_NOT_FOUND("Rating not found.", HttpStatus.NOT_FOUND),
    RATING_SCORE_INVALID("Rating score must be between 1 and 5.", HttpStatus.BAD_REQUEST),

    // ===== MEMBERSHIP =====
    MEMBERSHIP_PLAN_NOT_FOUND("Membership plan not found.", HttpStatus.NOT_FOUND),
    MEMBERSHIP_PLAN_NAME_ALREADY_EXISTS("Membership plan name already exists.", HttpStatus.CONFLICT),
    MEMBERSHIP_REQUIRED("Membership is required.", HttpStatus.FORBIDDEN),
    MEMBERSHIP_EXPIRED("Membership has expired.", HttpStatus.FORBIDDEN),

    // ===== PAYMENT =====
    PAYMENT_NOT_FOUND("Payment not found.", HttpStatus.NOT_FOUND),
    PAYMENT_CREATION_FAILED("Payment creation failed.", HttpStatus.INTERNAL_SERVER_ERROR),
    // 503 chứ không 500: đây là vấn đề cấu hình phía vận hành, không phải lỗi của người gọi
    PAYMENT_GATEWAY_NOT_CONFIGURED("Payment gateway is not configured.", HttpStatus.SERVICE_UNAVAILABLE),
    PLAYBACK_TOKEN_SECRET_MISSING("Playback token signing key is not configured.", HttpStatus.SERVICE_UNAVAILABLE),
    PAYMENT_VERIFICATION_FAILED("Payment verification failed.", HttpStatus.INTERNAL_SERVER_ERROR),
    
    // Khi link thanh toán PayOS đã quá 15 phút
    PAYMENT_LINK_EXPIRED("Payment link has expired.", HttpStatus.BAD_REQUEST),
    // Các lỗi cho phân hệ Hoàn tiền (Refund)
    REFUND_NOT_FOUND("Refund request not found.", HttpStatus.NOT_FOUND),
    REFUND_CANNOT_BE_PROCESSED("Refund request cannot be processed in its current status.", HttpStatus.BAD_REQUEST),
    PAYMENT_ORDER_NOT_REFUNDABLE("Payment order is not eligible for refund.", HttpStatus.BAD_REQUEST),
    REFUND_WINDOW_EXPIRED("Refund requests are allowed within 24 hours of payment completion.", HttpStatus.BAD_REQUEST),
    REFUND_ALREADY_REQUESTED("A refund request already exists for this payment order.", HttpStatus.CONFLICT),

    // ===== STREAMING =====
    EPISODE_NOT_READY("Episode is not ready for playback.", HttpStatus.BAD_REQUEST),
    MOVIE_NOT_SINGLE("Movie is not a single type.", HttpStatus.BAD_REQUEST),
    MOVIE_NOT_READY("Movie is not ready for playback.", HttpStatus.BAD_REQUEST),
    PLAYBACK_TOKEN_INVALID("Playback token is invalid.", HttpStatus.UNAUTHORIZED),

    // ===== FILE =====
    INVALID_FILE_TYPE("Invalid file type.", HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE("File exceeds the maximum allowed size.", HttpStatus.PAYLOAD_TOO_LARGE),

    // ===== SYSTEM & FRAMEWORK =====
    BAD_CREDENTIALS("Bad credentials.", HttpStatus.UNAUTHORIZED),
    VALIDATION_FAILED("Validation failed.", HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND("Resource not found.", HttpStatus.NOT_FOUND),
    UNAUTHORIZED("Unauthorized access.", HttpStatus.UNAUTHORIZED),
    ACCESS_DENIED("Access denied.", HttpStatus.FORBIDDEN),
    BAD_REQUEST("Bad request.", HttpStatus.BAD_REQUEST),
    TOO_MANY_REQUESTS("Too many requests. Please slow down.", HttpStatus.TOO_MANY_REQUESTS),
    INTERNAL_SERVER_ERROR("Internal server error.", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String message;
    private final HttpStatus status;

    ErrorCode(String message, HttpStatus status) {
        this.message = message;
        this.status = status;
    }
}
