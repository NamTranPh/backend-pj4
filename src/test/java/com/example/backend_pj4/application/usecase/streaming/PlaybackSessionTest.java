package com.example.backend_pj4.application.usecase.streaming;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import com.example.backend_pj4.domain.model.PlaybackSession;
import static org.assertj.core.api.Assertions.assertThat;

class PlaybackSessionTest {
    private final Instant start = Instant.parse("2026-12-13T00:00:00Z");

    @Test void countsOnlyAfterThirtySecondsAndOnlyOnce() {
        var session = PlaybackSession.start("s", "u", "m", null, 120, 0, start);
        assertThat(session.advance(10, start.plusSeconds(10), 30)).isFalse();
        assertThat(session.advance(30, start.plusSeconds(30), 30)).isTrue();
        assertThat(session.advance(30, start.plusSeconds(31), 30)).isFalse();
        assertThat(session.advance(60, start.plusSeconds(60), 30)).isFalse();
        assertThat(session.getCountedAt()).isEqualTo(start.plusSeconds(30));
    }
    @Test void impossibleSeekCannotCreateViewAndDoesNotBankIdleTime() {
        var session = PlaybackSession.start("s", "u", "m", null, 120, 0, start);
        assertThat(session.advance(80, start.plusSeconds(1), 30)).isFalse();
        assertThat(session.advance(81, start.plusSeconds(2), 30)).isFalse();
        assertThat(session.getWatchedSeconds()).isEqualTo(1);
        assertThat(session.advance(110, start.plusSeconds(200), 30)).isFalse();
    }
    @Test void shortContentUsesTrustedDurationAndResumeDoesNotCountOldPosition() {
        var shortVideo = PlaybackSession.start("s", "u", "m", null, 10, 0, start);
        assertThat(shortVideo.advance(10, start.plusSeconds(10), 30)).isTrue();
        var resumed = PlaybackSession.start("r", "u", "m", "e", 120, 90, start);
        assertThat(resumed.advance(90, start.plusSeconds(30), 30)).isFalse();
        assertThat(resumed.advance(120, start.plusSeconds(60), 30)).isTrue();
    }
}
