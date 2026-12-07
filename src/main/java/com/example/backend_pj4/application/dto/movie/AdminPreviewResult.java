package com.example.backend_pj4.application.dto.movie;

import com.example.backend_pj4.common.constants.enums.VideoStatus;

/**
 * Kq xem trước video dành cho quản trị viên.
 *
 * <p>type = "HLS": đã có master playlist (chỉ sinh ra sau publish + transcode) -> phát bằng
 * hls.js với token ngắn hạn
 *
 * <p>type = "RAW": chưa transcode -> trả presigned GET tới file gốc trong bucket raw,
 * cho phép admin kiểm tra file vừa upload ngay mà không cần publish, không cần membership.
 * URL này có thời hạn (expiresInSeconds) nên phải lấy lại khi mở lại trình xem.
 */
public record AdminPreviewResult(
        String type,
        String url,
        String token,
        int expiresInSeconds,
        VideoStatus status,
        String publicationStatus
) {
}
