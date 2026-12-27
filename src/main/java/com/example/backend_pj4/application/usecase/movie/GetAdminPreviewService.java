package com.example.backend_pj4.application.usecase.movie;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.movie.AdminPreviewResult;
import com.example.backend_pj4.application.port.in.movie.GetAdminPreviewUseCase;
import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.application.port.out.PlaybackTokenService;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.constants.enums.VideoStatus;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.Episode;
import com.example.backend_pj4.domain.model.Movie;
import com.example.backend_pj4.domain.repository.EpisodeRepository;
import com.example.backend_pj4.domain.repository.MovieRepository;
import com.example.backend_pj4.domain.repository.UploadSessionRepository;
import com.example.backend_pj4.application.usecase.streaming.VideoPublicationService;
import com.example.backend_pj4.infrastructure.config.properties.MinioProperties;
import com.example.backend_pj4.infrastructure.config.properties.PlaybackProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetAdminPreviewService implements GetAdminPreviewUseCase {

    private final MovieRepository movieRepository;
    private final EpisodeRepository episodeRepository;
    private final PlaybackTokenService playbackTokenService;
    private final FileStorageService fileStorageService;
    private final MinioProperties minioProperties;

    private final PlaybackProperties playbackProperties;
    private final VideoPublicationService publications;
    private final UploadSessionRepository sessions;

    @Override
    @Transactional(readOnly = true)
    public AdminPreviewResult previewMovie(String movieId, String userId) {
        Movie movie = movieRepository.findById(movieId)
                .or(() -> movieRepository.findBySlug(movieId))
                .orElseThrow(() -> new CustomException(ErrorCode.MOVIE_NOT_FOUND));

        return buildPreview(
                "MOVIE",
                movie.getId(),
                movie.getRawFileKey(),
                movie.getMasterPlaylistKey(),
                movie.getStatus(),
                userId,
                ErrorCode.MOVIE_NO_VIDEO);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminPreviewResult previewEpisode(String movieId, String episodeId, String userId) {
        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new CustomException(ErrorCode.EPISODE_NOT_FOUND));

        if (!episode.getMovieId().equals(movieId)) {
            throw new CustomException(ErrorCode.EPISODE_NOT_FOUND);
        }

        return buildPreview(
                "EPISODE",
                episode.getId(),
                episode.getRawFileKey(),
                episode.getMasterPlaylistKey(),
                episode.getStatus(),
                userId,
                ErrorCode.EPISODE_NO_VIDEO);
    }

    private AdminPreviewResult buildPreview(
            String contentType,
            String contentId,
            String rawFileKey,
            String masterPlaylistKey,
            VideoStatus status,
            String userId,
            ErrorCode noVideoError
    ) {
        var publication = publications.pending(contentId, "EPISODE".equals(contentType), rawFileKey, masterPlaylistKey);
        if (publication.isPresent()) {
            String name = sessions.fileNameByRawKey(rawFileKey).orElse(rawFileKey);
            String url = fileStorageService.getPresignedPreviewUrl(minioProperties.getBucketRaw(),
                    rawFileKey, playbackProperties.getRawPreviewTtlSeconds(), resolveContentType(name));
            String state = publication.get().state().name();
            return new AdminPreviewResult("RAW", url, null, playbackProperties.getRawPreviewTtlSeconds(), status, state);
        }
        if (masterPlaylistKey != null && !masterPlaylistKey.isBlank()) {
            String token = playbackTokenService.issueToken(contentId, contentType + "_PREVIEW", userId, masterPlaylistKey);
            String url = "/api/v1/stream/" + contentId + "/master.m3u8";
            return new AdminPreviewResult("HLS", url, token, playbackProperties.getTokenTtlSeconds(), status, "PUBLISHED");
        }

        throw new CustomException(noVideoError);
    }

    private String resolveContentType(String objectKey) {
        String lower = objectKey.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".webm")) {
            return "video/webm";
        }
        if (lower.endsWith(".mkv")) {
            return "video/x-matroska";
        }
        if (lower.endsWith(".mov")) {
            return "video/quicktime";
        }
        return lower.endsWith(".mp4") ? "video/mp4" : "application/octet-stream";
    }
}
