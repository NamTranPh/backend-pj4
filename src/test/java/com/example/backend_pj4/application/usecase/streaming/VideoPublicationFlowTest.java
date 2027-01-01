package com.example.backend_pj4.application.usecase.streaming;

import java.time.LocalDateTime;
import java.util.Optional;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.command.movie.RecordUploadPartCommand;
import com.example.backend_pj4.application.command.movie.StartUploadCommand;
import com.example.backend_pj4.application.dto.movie.AdminPreviewResult;
import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.application.port.out.VideoTranscoder.TranscodeResult;
import com.example.backend_pj4.application.usecase.episode.PublishEpisodeService;
import com.example.backend_pj4.application.usecase.movie.*;
import com.example.backend_pj4.common.constants.enums.*;
import com.example.backend_pj4.domain.model.*;
import com.example.backend_pj4.domain.repository.*;
import com.example.backend_pj4.infrastructure.config.properties.MinioProperties;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = "app.playback.token-secret=publication-test-secret")
@Transactional
class VideoPublicationFlowTest {
    @Autowired MovieRepository movies;
    @Autowired EpisodeRepository episodes;
    @Autowired StartUploadService start;
    @Autowired RecordUploadPartService record;
    @Autowired CompleteUploadService complete;
    @Autowired GetAdminPreviewService preview;
    @Autowired PublishMovieService publishMovie;
    @Autowired PublishEpisodeService publishEpisode;
    @Autowired VideoPublicationRepository jobs;
    @Autowired VideoPublicationService processor;
    @Autowired MinioProperties buckets;
    @MockitoBean FileStorageService storage;

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void replacementSurvivesFailureAndSwitchesOnlyAfterSuccess(boolean episode) {
        String oldMaster = "old/master.m3u8";
        Movie movie = movies.save(Movie.builder().title("A").slug(UUID.randomUUID().toString())
                .movieType(episode ? MovieType.SERIES : MovieType.SINGLE).visibility(VideoVisibility.PUBLIC)
                .status(VideoStatus.READY).masterPlaylistKey(episode ? null : oldMaster).build());
        String id = episode ? episodes.save(Episode.builder().title("A").movieId(movie.getId())
                .episodeNumber(1).status(VideoStatus.READY).masterPlaylistKey(oldMaster).build()).getId() : movie.getId();
        when(storage.initiateMultipartUpload(anyString(), anyString())).thenReturn("minio-upload");
        var session = start.execute(new StartUploadCommand(id, episode ? "episode" : "movie", "B.webm", 1024));
        String raw = session.rawFileKey();
        var part = new RecordUploadPartCommand(session.id(), 1, "a".repeat(32), 1024);
        record.execute(part);
        record.execute(part);
        when(storage.inspectObject(buckets.getBucketRaw(), raw))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(new FileStorageService.ObjectInfo(1024, Instant.now())));
        assertThat(complete.execute(session.id()).parts()).hasSize(1);
        complete.execute(session.id());
        verify(storage, times(1)).completeMultipartUpload(eq(buckets.getBucketRaw()), eq(raw), anyString(), anyList());
        when(storage.getPresignedPreviewUrl(buckets.getBucketRaw(), raw, 900, "video/webm")).thenReturn("raw-url");

        assertThat(view(episode, movie.getId(), id)).extracting(AdminPreviewResult::type, AdminPreviewResult::url,
                AdminPreviewResult::publicationStatus).containsExactly("RAW", "raw-url", "STAGED");
        publish(episode, id);
        VideoPublication first = processor.claim(jobs.find(raw).orElseThrow(), LocalDateTime.now()).orElseThrow();
        assertThat(master(episode, id)).isEqualTo(oldMaster);
        assertThat(processor.finish(first, null)).isFalse();
        assertThat(master(episode, id)).isEqualTo(oldMaster);
        assertThat(view(episode, movie.getId(), id).publicationStatus()).isEqualTo("FAILED");

        publish(episode, id);
        VideoPublication retry = processor.claim(jobs.find(raw).orElseThrow(), LocalDateTime.now()).orElseThrow();
        var result = new TranscodeResult("new/master.m3u8", "[]", 60);
        assertThat(processor.finish(first, result)).isFalse();
        assertThat(processor.finish(retry, result)).isTrue();
        assertThat(master(episode, id)).isEqualTo(result.masterPlaylistKey());
        assertThat(view(episode, movie.getId(), id).type()).isEqualTo("HLS");
    }

    @org.junit.jupiter.api.Test
    void olderRawObjectsAreDistinguishedFromUnpublishedLegacyReplacements() {
        String raw = "legacy/input.mp4";
        String master = "legacy/master.m3u8";
        Instant t = Instant.parse("2026-01-01T00:00:00Z");
        when(storage.inspectObject(buckets.getBucketProcessed(), master))
                .thenReturn(Optional.of(new FileStorageService.ObjectInfo(200, t)));
        when(storage.inspectObject(buckets.getBucketRaw(), raw))
                        .thenReturn(Optional.empty())
                        .thenReturn(Optional.of(new FileStorageService.ObjectInfo(100, t.minusSeconds(10))))
                        .thenReturn(Optional.of(new FileStorageService.ObjectInfo(100, t.plusSeconds(10))));
        assertThat(processor.pending("movie", false, raw, master)).isEmpty();
        assertThat(processor.pending("movie", false, raw, master)).isEmpty();
        assertThat(processor.pending("movie", false, raw, master)).isPresent();
    }

    @org.junit.jupiter.api.Test
    void mismatchedStoredSizeCannotCreatePublication() {
        when(storage.initiateMultipartUpload(anyString(), anyString())).thenReturn("upload");
        var session = start.execute(new StartUploadCommand("movie", "movie", "clip.mp4", 1024));
        record.execute(new RecordUploadPartCommand(session.id(), 1, "a".repeat(32), 1024));
        when(storage.inspectObject(buckets.getBucketRaw(), session.rawFileKey()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(new FileStorageService.ObjectInfo(1000, Instant.now())));
        assertThatThrownBy(() -> complete.execute(session.id()))
                .isInstanceOf(com.example.backend_pj4.common.exceptions.CustomException.class);
        assertThat(jobs.find(session.rawFileKey())).isEmpty();
    }

    private String master(boolean episode, String id) {
        return episode ? episodes.findById(id).orElseThrow().getMasterPlaylistKey()
                : movies.findById(id).orElseThrow().getMasterPlaylistKey();
    }

    private AdminPreviewResult view(boolean episode, String movieId, String id) {
        return episode ? preview.previewEpisode(movieId, id, "admin") : preview.previewMovie(id, "admin");
    }

    private void publish(boolean episode, String id) {
        if (episode) publishEpisode.execute(id);
        else publishMovie.execute(id);
    }
}
