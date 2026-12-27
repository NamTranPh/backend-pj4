package com.example.backend_pj4.application.usecase.movie;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.port.in.movie.CancelUploadUseCase;
import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.UploadSession;
import com.example.backend_pj4.domain.repository.UploadSessionRepository;
import com.example.backend_pj4.infrastructure.config.properties.MinioProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CancelUploadService implements CancelUploadUseCase {

    private final MinioProperties storageProperties;
    private final UploadSessionRepository uploadSessionRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public void execute(String sessionId) {
        UploadSession session = uploadSessionRepository.lockById(sessionId)
                .orElseThrow(() -> new CustomException(ErrorCode.UPLOAD_SESSION_NOT_FOUND));

        if ("ACTIVE".equals(session.getStatus())) {
            String bucket = storageProperties.getBucketRaw();
            if (fileStorageService.inspectObject(bucket, session.getRawFileKey()).isPresent()) {
                fileStorageService.delete(bucket, session.getRawFileKey());
            } else {
                fileStorageService.abortMultipartUpload(bucket, session.getRawFileKey(), session.getUploadId());
            }
            uploadSessionRepository.deleteById(sessionId);
        }
    }
}
