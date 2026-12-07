package com.example.backend_pj4.application.port.out;

import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface FileStorageService {
    String upload(String bucket, String folder, String filename, InputStream data, long size, String contentType);
    void delete(String bucket, String objectKey);
    String getPublicUrl(String bucket, String objectKey);
    String getPresignedGetUrl(String bucket, String objectKey, int expirySeconds);
    /**
     * Presigned GET dùng cho xem trước file gốc: override Content-Type/Disposition để trình duyệt
     * phát được video dù object lưu dạng application/octet-stream.
     */
    String getPresignedPreviewUrl(String bucket, String objectKey, int expirySeconds, String contentType);
    InputStream getObject(String bucket, String key);

    Optional<ObjectInfo> inspectObject(String bucket, String objectKey);

    String initiateMultipartUpload(String bucket, String objectKey);
    String getPresignedUploadUrl(String bucket, String objectKey, String uploadId, int partNumber, int expirySeconds);
    void completeMultipartUpload(String bucket, String objectKey, String uploadId, List<PartETag> parts);
    void abortMultipartUpload(String bucket, String objectKey, String uploadId);

    List<StorageItem> listObjects(String bucket, String prefix);

    record ObjectInfo(long size, Instant modifiedAt) {}
    record PartETag(int partNumber, String etag) {}
    record StorageItem(String objectKey, Instant lastModified) {}
}
