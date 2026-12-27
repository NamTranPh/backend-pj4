package com.example.backend_pj4.application.usecase.movie;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.movie.UploadPartResult;
import com.example.backend_pj4.application.dto.movie.UploadSessionResult;
import com.example.backend_pj4.application.port.in.movie.CompleteUploadUseCase;
import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.application.service.VideoUploadParts;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.constants.UploadConstants;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.Episode;
import com.example.backend_pj4.domain.model.Movie;
import com.example.backend_pj4.domain.model.UploadSession;
import com.example.backend_pj4.domain.model.VideoPublication;
import com.example.backend_pj4.domain.repository.EpisodeRepository;
import com.example.backend_pj4.domain.repository.MovieRepository;
import com.example.backend_pj4.domain.repository.UploadSessionRepository;
import com.example.backend_pj4.domain.repository.VideoPublicationRepository;
import com.example.backend_pj4.infrastructure.config.properties.MinioProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompleteUploadService implements CompleteUploadUseCase {

    private final VideoPublicationRepository publications;
    private final MinioProperties storageProperties;
    private final UploadSessionRepository uploadSessionRepository;
    private final FileStorageService fileStorageService;
    private final MovieRepository movieRepository;
    private final EpisodeRepository episodeRepository;

    @Override
    @Transactional
    public UploadSessionResult execute(String sessionId) {
        UploadSession session = uploadSessionRepository.lockById(sessionId)
                .orElseThrow(() -> new CustomException(ErrorCode.UPLOAD_SESSION_NOT_FOUND));

        if ("COMPLETED".equals(session.getStatus())) {
            return result(session);
        }
        if (!"ACTIVE".equals(session.getStatus())) {
            throw new CustomException(ErrorCode.UPLOAD_ALREADY_COMPLETED);
        }
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new CustomException(ErrorCode.UPLOAD_SESSION_EXPIRED);
        }
        List<FileStorageService.PartETag> parts = VideoUploadParts.ordered(session).stream()
                .map(p -> new FileStorageService.PartETag(p.getPartNumber(), p.getEtag())).toList();
        String bucket = storageProperties.getBucketRaw();
        // A previous request may have committed to MinIO and rolled back in MySQL.
        var object = fileStorageService.inspectObject(bucket, session.getRawFileKey());
        if (object.isEmpty()) {
            fileStorageService.completeMultipartUpload(bucket, session.getRawFileKey(), session.getUploadId(), parts);
            object = fileStorageService.inspectObject(bucket, session.getRawFileKey());
        }
        if (object.isEmpty() || object.get().size() != session.getFileSizeBytes()) {
            throw new CustomException(ErrorCode.UPLOAD_INVALID_FILE_SIZE);
        }

        UploadSession completed = session.toBuilder().status("COMPLETED").build();
        UploadSession saved = uploadSessionRepository.save(completed);

        updateTargetRawFileKey(saved);
        publications.save(VideoPublication.staged(saved.getRawFileKey(), saved.getTargetId(),
                "episode".equalsIgnoreCase(saved.getTargetType())));

        return result(saved);
    }

    private UploadSessionResult result(UploadSession saved) {
        List<UploadPartResult> partResults = saved.getParts().stream()
                .map(p -> new UploadPartResult(p.getPartNumber(), p.getEtag(), p.getSizeBytes(), p.getUploadedAt()))
                .toList();

        return new UploadSessionResult(
                saved.getId(), saved.getTargetId(), saved.getUploadId(),
                saved.getRawFileKey(), storageProperties.getBucketRaw(), saved.getFileSizeBytes(),
                saved.getFileName(), UploadConstants.PART_SIZE_BYTES,
                saved.getStatus(), partResults,
                saved.getExpiresAt(), saved.getCreatedAt()
        );
    }

    private void updateTargetRawFileKey(UploadSession session) {
        String targetType = session.getTargetType();
        String targetId = session.getTargetId();
        String rawFileKey = session.getRawFileKey();

        if ("MOVIE".equalsIgnoreCase(targetType)) {
            Movie movie = movieRepository.lockById(targetId)
                    .orElseThrow(() -> new CustomException(ErrorCode.MOVIE_NOT_FOUND));
            movieRepository.save(movie.toBuilder().rawFileKey(rawFileKey).build());
        } else if ("EPISODE".equalsIgnoreCase(targetType)) {
            Episode episode = episodeRepository.lockById(targetId)
                    .orElseThrow(() -> new CustomException(ErrorCode.EPISODE_NOT_FOUND));
            episodeRepository.save(episode.toBuilder().rawFileKey(rawFileKey).build());
        }
    }
}
