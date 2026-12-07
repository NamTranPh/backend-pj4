package com.example.backend_pj4.infrastructure.jobs;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.application.port.out.VideoTranscoder;
import com.example.backend_pj4.application.port.out.VideoTranscoder.TranscodeCommand;
import com.example.backend_pj4.application.usecase.streaming.VideoPublicationService;
import com.example.backend_pj4.domain.model.VideoPublication;
import com.example.backend_pj4.domain.repository.VideoPublicationRepository;
import com.example.backend_pj4.infrastructure.config.properties.MinioProperties;
import com.example.backend_pj4.infrastructure.config.properties.PublicationProperties;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class VideoPublicationWorker {
    private final VideoPublicationRepository publications;
    private final VideoPublicationService service;
    private final VideoTranscoder transcoder;
    private final FileStorageService storage;
    private final PublicationProperties properties;
    private final MinioProperties buckets;
    private final ThreadPoolTaskExecutor executor;
    private final Map<String, VideoPublication> running = new ConcurrentHashMap<>();

    public VideoPublicationWorker(VideoPublicationRepository publications, VideoPublicationService service,
                                  VideoTranscoder transcoder, FileStorageService storage, MinioProperties buckets,
                                  PublicationProperties properties,
                                  @Qualifier("transcodeExecutor") ThreadPoolTaskExecutor executor) {
        this.publications = publications;
        this.service = service;
        this.transcoder = transcoder;
        this.storage = storage;
        this.buckets = buckets;
        this.properties = properties;
        this.executor = executor;
    }

    @Scheduled(fixedDelayString = "${app.publication.poll-ms}")
    public void dispatch() {
        LocalDateTime now = LocalDateTime.now();
        running.values().forEach(job -> publications.renew(job.rawKey(), job.attempt(),
                now.plus(properties.getWorkerLease())));
        int capacity = executor.getCorePoolSize() - running.size();
        if (capacity <= 0) return;
        for (VideoPublication candidate : publications.claimable(now, capacity)) {
            service.claim(candidate, now).ifPresent(job -> {
                running.put(job.attempt(), job);
                try {
                    executor.execute(() -> process(job));
                } catch (RuntimeException ex) {
                    running.remove(job.attempt());
                    throw ex;
                }
            });
        }
    }

    private void process(VideoPublication job) {
        try {
            String prefix = (job.episode() ? "episodes/" : "movies/") + job.contentId() + "/" + job.attempt();
            var result = transcoder.transcode(new TranscodeCommand(job.contentId(), buckets.getBucketRaw(),
                    job.rawKey(), buckets.getBucketProcessed(), prefix));
            if (service.finish(job, result)) storage.delete(buckets.getBucketRaw(), job.rawKey());
        } catch (RuntimeException ex) {
            log.error("Video publication failed for {} attempt {}", job.contentId(), job.attempt(), ex);
            service.finish(job, null);
        } finally {
            running.remove(job.attempt());
        }
    }
}
