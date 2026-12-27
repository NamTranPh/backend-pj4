package com.example.backend_pj4.application.usecase.streaming;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Arrays;
import java.util.UUID;

import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.backend_pj4.application.command.movie.RecordUploadPartCommand;
import com.example.backend_pj4.application.command.movie.StartUploadCommand;
import com.example.backend_pj4.application.dto.movie.AdminPreviewResult;
import com.example.backend_pj4.application.dto.streaming.PlayContentResult;
import com.example.backend_pj4.application.usecase.episode.PublishEpisodeService;
import com.example.backend_pj4.application.usecase.movie.*;
import com.example.backend_pj4.common.constants.enums.*;
import com.example.backend_pj4.domain.model.Episode;
import com.example.backend_pj4.domain.model.Movie;
import com.example.backend_pj4.domain.repository.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/** Run against disposable MySQL and MinIO with ffmpeg/ffprobe on PATH. */
@EnabledIfEnvironmentVariable(named = "VIDEO_MEDIA_ACCEPTANCE", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.playback.token-secret=media-acceptance-test-key", "app.publication.poll-ms=250"})
class VideoPublicationMediaTest {
    @LocalServerPort int port;
    @TempDir Path files;
    @Autowired TransactionTemplate tx;
    @Autowired MovieRepository movies;
    @Autowired EpisodeRepository episodes;
    @Autowired StartUploadService start;
    @Autowired GetPartUrlsService urls;
    @Autowired RecordUploadPartService record;
    @Autowired CompleteUploadService complete;
    @Autowired GetAdminPreviewService preview;
    @Autowired PublishMovieService publishMovie;
    @Autowired PublishEpisodeService publishEpisode;
    @Autowired PlayMovieService playMovie;
    @Autowired PlayEpisodeService playEpisode;
    private final HttpClient http = HttpClient.newHttpClient();

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void multipartToHlsAndExistingViewerAcrossReplacement(boolean episode) throws Exception {
        String slug = UUID.randomUUID().toString();
        String movieId = tx.execute(s -> movies.save(Movie.builder().title("Media test").slug(slug)
                .movieType(episode ? MovieType.SERIES : MovieType.SINGLE).visibility(VideoVisibility.PUBLIC)
                .status(VideoStatus.DRAFT).build()).getId());
        String id = episode ? tx.execute(s -> episodes.save(Episode.builder().movieId(movieId)
                .episodeNumber(1).status(VideoStatus.DRAFT).title("Episode").build()).getId()) : movieId;

        upload(episode, id, clip("red"));
        publishAndWait(episode, movieId, id);
        if (episode) publishMovie.execute(movieId);
        PlayContentResult a = play(episode, slug);
        byte[] segmentA = firstSegment(a.playbackUrl());

        byte[] blue = clip("blue");
        upload(episode, id, blue);
        AdminPreviewResult pending = view(episode, movieId, id);
        assertThat(pending.type()).isEqualTo("RAW");
        var raw = fetch(pending.url());
        assertThat(raw.headers().firstValue("Content-Type")).contains("video/mp4");
        assertThat(raw.body()).isEqualTo(blue);
        assertThat(firstSegment(play(episode, slug).playbackUrl())).isEqualTo(segmentA);

        publishAndWait(episode, movieId, id);
        PlayContentResult b = play(episode, slug);
        assertThat(firstSegment(b.playbackUrl())).isNotEqualTo(segmentA);
        String refreshedA = a.playbackUrl().replace(a.playbackToken(), b.playbackToken());
        assertThat(firstSegment(refreshedA)).isEqualTo(segmentA);
    }

    @org.junit.jupiter.api.Test
    void multipartCanRequestFreshUrlsPerBatchAndResumeAtLastPart() throws Exception {
        String id = tx.execute(s -> movies.save(Movie.builder().slug(UUID.randomUUID().toString())
                .title("Multipart test").movieType(MovieType.SINGLE).visibility(VideoVisibility.PUBLIC)
                .status(VideoStatus.DRAFT).build()).getId());
        byte[] first = new byte[(int) com.example.backend_pj4.common.constants.UploadConstants.PART_SIZE_BYTES];
        byte[] last = {1, 2, 3};
        var session = start.execute(new StartUploadCommand(id, "movie", "clip.webm", first.length + last.length));
        String firstUrl = urls.execute(session.id(), List.of(1)).getFirst().uploadUrl();
        putPart(session.id(), 1, firstUrl, first);
        urls.execute(session.id(), List.of(2));
        String freshUrl = urls.execute(session.id(), List.of(2)).getFirst().uploadUrl();
        putPart(session.id(), 2, freshUrl, last);
        assertThat(complete.execute(session.id()).parts()).hasSize(2);
        var preview = view(false, id, id);
        var raw = fetch(preview.url());
        assertThat(raw.headers().firstValue("Content-Type")).contains("video/webm");
        assertThat(raw.body()).hasSize(first.length + last.length);
        assertThat(Arrays.copyOfRange(raw.body(), first.length, raw.body().length)).isEqualTo(last);
    }

    private PlayContentResult play(boolean episode, String slug) {
        return episode ? playEpisode.execute("viewer", slug, 1) : playMovie.execute("viewer", slug);
    }

    private byte[] clip(String color) throws Exception {
        Path file = files.resolve(color + ".mp4");
        Process process = new ProcessBuilder("ffmpeg", "-loglevel", "error", "-f", "lavfi", "-i",
                "color=c=" + color + ":s=320x180:d=1", "-c:v", "libx264", file.toString()).inheritIO().start();
        assertThat(process.waitFor()).isZero();
        return Files.readAllBytes(file);
    }

    private void upload(boolean episode, String id, byte[] data) throws Exception {
        var session = start.execute(new StartUploadCommand(id, episode ? "episode" : "movie", "video.mp4", data.length));
        String put = urls.execute(session.id(), List.of(1)).getFirst().uploadUrl();
        putPart(session.id(), 1, put, data);
        assertThat(complete.execute(session.id()).status()).isEqualTo("COMPLETED");
    }

    private void putPart(String id, int number, String put, byte[] data) throws Exception {
        var response = http.send(HttpRequest.newBuilder(URI.create(put)).header("Origin", "http://localhost:5174")
                .PUT(HttpRequest.BodyPublishers.ofByteArray(data)).build(), HttpResponse.BodyHandlers.discarding());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().allValues("Access-Control-Expose-Headers").toString().toLowerCase())
                .contains("etag");
        record.execute(new RecordUploadPartCommand(id, number,
                response.headers().firstValue("ETag").orElseThrow(), data.length));
    }

    private void publishAndWait(boolean episode, String movieId, String id) {
        if (episode) publishEpisode.execute(id);
        else publishMovie.execute(id);
        await().atMost(Duration.ofSeconds(45)).until(() -> view(episode, movieId, id).type().equals("HLS"));
    }

    private AdminPreviewResult view(boolean episode, String movieId, String id) {
        return episode ? preview.previewEpisode(movieId, id, "admin") : preview.previewMovie(id, "admin");
    }

    private HttpResponse<byte[]> fetch(String url) throws Exception {
        URI uri = URI.create(url);
        if (!uri.isAbsolute()) uri = URI.create("http://127.0.0.1:" + port).resolve(uri);
        var response = http.send(HttpRequest.newBuilder(uri).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
        assertThat(response.statusCode()).isEqualTo(200);
        return response;
    }

    private byte[] firstSegment(String master) throws Exception {
        String path = master;
        for (int playlist = 0; playlist < 2; playlist++) {
            String text = new String(fetch(path).body(), java.nio.charset.StandardCharsets.UTF_8);
            assertThat(text).startsWith("#EXTM3U");
            path = text.lines().filter(line -> !line.isBlank() && !line.startsWith("#")).findFirst().orElseThrow();
        }
        byte[] segment = fetch(path).body();
        assertThat(segment.length).isPositive();
        return segment;
    }
}
