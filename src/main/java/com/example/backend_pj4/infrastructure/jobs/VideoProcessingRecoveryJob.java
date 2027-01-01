package com.example.backend_pj4.infrastructure.jobs;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.common.constants.enums.VideoStatus;
import com.example.backend_pj4.common.constants.enums.NotificationType;
import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;
import com.example.backend_pj4.application.port.in.notification.NotifyAdminsUseCase;
import com.example.backend_pj4.domain.model.Episode;
import com.example.backend_pj4.domain.model.Movie;
import com.example.backend_pj4.domain.repository.EpisodeRepository;
import com.example.backend_pj4.domain.repository.MovieRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class VideoProcessingRecoveryJob {

    private final MovieRepository movieRepository;
    private final EpisodeRepository episodeRepository;
    private final NotifyAdminsUseCase notifyAdmins;

    public VideoProcessingRecoveryJob(MovieRepository movieRepository, EpisodeRepository episodeRepository,
                                      NotifyAdminsUseCase notifyAdmins) {
        this.movieRepository = movieRepository;
        this.episodeRepository = episodeRepository;
        this.notifyAdmins = notifyAdmins;
    }

    /**
     * Chạy định kỳ 15 phút để quét các phim hoặc tập phim bị treo ở PROCESSING > 45 phút
     * (thường do server restart hoặc FFmpeg process bị crash ngang lúc @Async đang chạy).
     * Chuyển trạng thái về FAILED để Admin có thể kiểm tra và chủ động bấm "Xuất bản" lại.
     */
    @Scheduled(fixedDelayString = "${app.jobs.video-processing-recovery-delay-ms}",
            initialDelayString = "${app.jobs.video-processing-recovery-initial-delay-ms}")
    @Transactional
    public void recoverStuckProcessingVideos() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(45);

        List<Movie> stuckMovies = movieRepository.findStuckProcessingMovies(threshold);
        if (!stuckMovies.isEmpty()) {
            log.warn("Found {} stuck PROCESSING movies older than 45m, marking as FAILED", stuckMovies.size());
            for (Movie movie : stuckMovies) {
                var current = movieRepository.lockById(movie.getId());
                if (current.isEmpty() || current.get().getStatus() != VideoStatus.PROCESSING) continue;
                movieRepository.save(current.get().toBuilder().status(VideoStatus.FAILED).build());
                notifyAdmins.execute(NotificationType.VIDEO_PROCESSING_FAILED, "Phim xử lý thất bại",
                        "Quá thời gian xử lý; kiểm tra và thử lại.", NotificationReferenceType.MOVIE, movie.getId());
                log.info("Recovered stuck movie: id={}, title={}", movie.getId(), movie.getTitle());
            }
        }

        List<Episode> stuckEpisodes = episodeRepository.findStuckProcessingEpisodes(threshold);
        if (!stuckEpisodes.isEmpty()) {
            log.warn("Found {} stuck PROCESSING episodes older than 45m, marking as FAILED", stuckEpisodes.size());
            for (Episode episode : stuckEpisodes) {
                var current = episodeRepository.lockById(episode.getId());
                if (current.isEmpty() || current.get().getStatus() != VideoStatus.PROCESSING) continue;
                episodeRepository.save(current.get().toBuilder().status(VideoStatus.FAILED).build());
                notifyAdmins.execute(NotificationType.VIDEO_PROCESSING_FAILED, "Tập phim xử lý thất bại",
                        "Quá thời gian xử lý; kiểm tra và thử lại.", NotificationReferenceType.EPISODE, episode.getId());
                log.info("Recovered stuck episode: id={}, title={}, epNumber={}",
                        episode.getId(), episode.getTitle(), episode.getEpisodeNumber());
            }
        }
    }
}
