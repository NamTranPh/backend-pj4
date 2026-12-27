package com.example.backend_pj4.domain.repository;

import java.util.List;
import java.util.Optional;

import com.example.backend_pj4.domain.model.UploadSession;

public interface UploadSessionRepository {
    UploadSession save(UploadSession session);
    Optional<UploadSession> findById(String id);
    Optional<UploadSession> lockById(String id);
    /** Phiên quá hạn, job dọn dẹp dùng để huỷ multipart upload bỏ dở. */
    List<UploadSession> findExpired();
    Optional<String> fileNameByRawKey(String key);
    void addPart(String sessionId, int partNumber, String etag, long sizeBytes);
    void deleteById(String id);
}
