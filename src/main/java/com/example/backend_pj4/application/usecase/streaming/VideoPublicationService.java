package com.example.backend_pj4.application.usecase.streaming;

import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.application.port.in.notification.NotifyAdminsUseCase;
import com.example.backend_pj4.common.constants.enums.NotificationType;
import com.example.backend_pj4.common.constants.enums.NotificationReferenceType;

import com.example.backend_pj4.infrastructure.config.properties.MinioProperties;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.port.out.VideoTranscoder.TranscodeResult;
import com.example.backend_pj4.common.constants.enums.VideoStatus;
import com.example.backend_pj4.domain.model.VideoPublication;
import com.example.backend_pj4.domain.model.VideoPublication.State;
import com.example.backend_pj4.domain.repository.EpisodeRepository;
import com.example.backend_pj4.domain.repository.MovieRepository;
import com.example.backend_pj4.domain.repository.VideoPublicationRepository;
import com.example.backend_pj4.infrastructure.config.properties.PublicationProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VideoPublicationService {
    private final PublicationProperties properties;
    private final VideoPublicationRepository publications;
    private final MovieRepository movies;
    private final EpisodeRepository episodes;
    private final NotifyAdminsUseCase notifyAdmins;

    private final FileStorageService storage;
    private final MinioProperties buckets;

    /** Older uploads have no publication row. A newer raw object represents a pending replacement. */
    public Optional<VideoPublication> pending(String id, boolean episode, String raw, String master) {
        if (raw == null || raw.isBlank()) return Optional.empty();
        var saved = publications.find(raw);
        if (saved.isPresent()) return saved.filter(p -> p.state() != State.PUBLISHED);
        if (master != null && !master.isBlank()) {
            var source = storage.inspectObject(buckets.getBucketRaw(), raw);
            if (source.isEmpty()) return Optional.empty();
            var published = storage.inspectObject(buckets.getBucketProcessed(), master);
            if (published.isPresent() && !source.get().modifiedAt().isAfter(published.get().modifiedAt())) {
                return Optional.empty();
            }
        }
        return Optional.of(VideoPublication.staged(raw, id, episode));
    }

    /** Caller holds the target row lock until its publish transaction commits. */
    public boolean queue(String id, boolean episode, String raw, String master) {
        var pending = pending(id, episode, raw, master);
        if (pending.isEmpty()) return false;
        VideoPublication p = pending.get();
        if (p.state() == State.STAGED || p.state() == State.FAILED) publications.save(p.queued());
        return true;
    }

    @Transactional
    public Optional<VideoPublication> claim(VideoPublication candidate, LocalDateTime now) {
        String currentRaw = lockRawKey(candidate);
        VideoPublication p = publications.find(candidate.rawKey()).orElseThrow();
        if (!p.claimable(now)) return Optional.empty();
        if (!p.rawKey().equals(currentRaw)) {
            publications.save(p.finished(false));
            return Optional.empty();
        }
        VideoPublication running = p.running(UUID.randomUUID().toString(), now.plus(properties.getWorkerLease()));
        publications.save(running);
        return Optional.of(running);
    }

    @Transactional
    public boolean finish(VideoPublication job, TranscodeResult result) {
        String currentRaw = lockRawKey(job);
        VideoPublication p = publications.find(job.rawKey()).orElseThrow();
        if (p.state() != State.RUNNING || !job.attempt().equals(p.attempt())) return false;
        boolean current = p.rawKey().equals(currentRaw);
        publications.save(p.finished(current && result != null));
        if (!current) return false;
        if (p.episode()) {
            var episode = episodes.findById(p.contentId()).orElseThrow();
            if (result != null) {
                episodes.save(episode.toBuilder().status(VideoStatus.READY).rawFileKey(null)
                        .masterPlaylistKey(result.masterPlaylistKey()).resolutions(result.resolutions())
                        .duration(result.durationSeconds()).build());
            } else if (episode.getMasterPlaylistKey() == null) {
                episodes.save(episode.toBuilder().status(VideoStatus.FAILED).build());
                if (episode.getStatus() != VideoStatus.FAILED) notifyAdmins.execute(NotificationType.VIDEO_PROCESSING_FAILED,
                        "Tập phim xử lý thất bại", "Kiểm tra và thử xuất bản lại tập phim.", NotificationReferenceType.EPISODE, episode.getId());
            }
        } else {
            var movie = movies.findById(p.contentId()).orElseThrow();
            if (result != null) {
                movies.save(movie.toBuilder().status(VideoStatus.READY).rawFileKey(null)
                        .masterPlaylistKey(result.masterPlaylistKey()).resolutions(result.resolutions())
                        .duration(result.durationSeconds()).build());
            } else if (movie.getMasterPlaylistKey() == null) {
                movies.save(movie.toBuilder().status(VideoStatus.FAILED).build());
                if (movie.getStatus() != VideoStatus.FAILED) notifyAdmins.execute(NotificationType.VIDEO_PROCESSING_FAILED,
                        "Phim xử lý thất bại", "Kiểm tra và thử xuất bản lại phim.", NotificationReferenceType.MOVIE, movie.getId());
            }
        }
        return result != null;
    }

    private String lockRawKey(VideoPublication p) {
        return p.episode()
                ? episodes.lockById(p.contentId()).map(e -> e.getRawFileKey()).orElse(null)
                : movies.lockById(p.contentId()).map(m -> m.getRawFileKey()).orElse(null);
    }
}
