package com.example.backend_pj4.application.usecase.streaming;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.port.in.streaming.StreamPlaybackUseCase;
import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.application.port.out.PlaybackTokenService;
import com.example.backend_pj4.application.port.out.PlaybackTokenService.PlaybackTokenPayload;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.EpisodeRepository;
import com.example.backend_pj4.domain.repository.MovieRepository;
import com.example.backend_pj4.infrastructure.config.properties.MinioProperties;

@Service
public class StreamPlaybackService implements StreamPlaybackUseCase {

    private final PlaybackTokenService playbackTokenService;
    private final FileStorageService fileStorageService;
    private final MovieRepository movieRepository;
    private final EpisodeRepository episodeRepository;
    private final MinioProperties minioProperties;
    private final com.example.backend_pj4.application.service.PlaybackAccessPolicy access;

    public StreamPlaybackService(
            PlaybackTokenService playbackTokenService,
            FileStorageService fileStorageService,
            MovieRepository movieRepository,
            EpisodeRepository episodeRepository,
            MinioProperties minioProperties,
            com.example.backend_pj4.application.service.PlaybackAccessPolicy access
    ) {
        this.playbackTokenService = playbackTokenService;
        this.fileStorageService = fileStorageService;
        this.movieRepository = movieRepository;
        this.episodeRepository = episodeRepository;
        this.minioProperties = minioProperties;
        this.access = access;
    }

    @Override
    @Transactional(readOnly = true)
    public String getMasterPlaylist(String contentId, String playbackToken, String revision) {
        String masterKey = resolveMasterPlaylistKey(contentId, playbackToken, revision);

        try (InputStream is = openProcessed(masterKey)) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Không đọc được master playlist " + masterKey, e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public InputStream getSegment(String contentId, String playbackToken, String segmentPath, String revision) {
        // Kiểm trước khi chạm tới storage: segmentPath đến thẳng từ URL, "../" sẽ đọc được
        // object ngoài thư mục của nội dung này.
        if (segmentPath.contains("..") || segmentPath.startsWith("/")) {
            throw new CustomException(ErrorCode.PLAYBACK_TOKEN_INVALID);
        }

        String masterKey = resolveMasterPlaylistKey(contentId, playbackToken, revision);
        int lastSlash = masterKey.lastIndexOf('/');
        String baseDir = lastSlash >= 0 ? masterKey.substring(0, lastSlash + 1) : "";

        return openProcessed(baseDir + segmentPath);
    }

    /**
     * Xác thực token rồi tra khoá object để đọc master playlist. Nếu token không hợp lệ, ném ra ngoại lệ.
     */
    private String resolveMasterPlaylistKey(String contentId, String playbackToken, String revision) {
        PlaybackTokenPayload payload = playbackTokenService.verifyToken(playbackToken);
        if (!payload.contentId().equals(contentId)) {
            throw new CustomException(ErrorCode.PLAYBACK_TOKEN_INVALID);
        }
        boolean preview = payload.contentType().endsWith("_PREVIEW");
        String contentType = preview ? payload.contentType().replace("_PREVIEW", "") : payload.contentType();
        String currentKey;
        boolean premium;
        if ("MOVIE".equals(contentType)) {
            var movie = movieRepository.findById(contentId)
                    .orElseThrow(() -> new CustomException(ErrorCode.MOVIE_NOT_FOUND));
            currentKey = movie.getMasterPlaylistKey();
            premium = Boolean.TRUE.equals(movie.getIsPremium());
        } else if ("EPISODE".equals(contentType)) {
            var episode = episodeRepository.findById(contentId)
                    .orElseThrow(() -> new CustomException(ErrorCode.EPISODE_NOT_FOUND));
            var movie = movieRepository.findById(episode.getMovieId())
                    .orElseThrow(() -> new CustomException(ErrorCode.MOVIE_NOT_FOUND));
            currentKey = episode.getMasterPlaylistKey();
            premium = Boolean.TRUE.equals(episode.getIsPremium()) || Boolean.TRUE.equals(movie.getIsPremium());
        } else {
            throw new CustomException(ErrorCode.PLAYBACK_TOKEN_INVALID);
        }
        access.check(payload.userId(), premium, preview);
        if (currentKey == null || currentKey.isBlank()) throw new CustomException(ErrorCode.MOVIE_NOT_READY);
        if (revision != null) {
            return playbackTokenService.resolveRevision(contentId, payload.contentType(), revision);
        }
        return payload.masterPlaylistKey() == null ? currentKey : payload.masterPlaylistKey();
    }

    private InputStream openProcessed(String objectKey) {
        return fileStorageService.getObject(minioProperties.getBucketProcessed(), objectKey);
    }
}
