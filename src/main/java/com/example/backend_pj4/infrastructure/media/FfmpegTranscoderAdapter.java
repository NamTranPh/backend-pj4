package com.example.backend_pj4.infrastructure.media;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.application.port.out.VideoTranscoder;
import com.example.backend_pj4.infrastructure.config.properties.TranscodeProperties;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class FfmpegTranscoderAdapter implements VideoTranscoder {

    private enum Encoder { NVENC, AMF, LIBX264 }

    private final FileStorageService fileStorageService;
    private final TranscodeProperties properties;

    private volatile Encoder chosenEncoder;

    public FfmpegTranscoderAdapter(FileStorageService fileStorageService, TranscodeProperties properties) {
        this.fileStorageService = fileStorageService;
        this.properties = properties;
    }

    @Override
    public TranscodeResult transcode(TranscodeCommand command) {
        Path workDir = null;
        try {
            workDir = Files.createTempDirectory("transcode-" + command.contentId());
            Path rawFile = workDir.resolve("input.mp4");

            log.info("Downloading raw video: bucket={}, key={}", command.rawBucket(), command.rawFileKey());
            try (InputStream is = fileStorageService.getObject(command.rawBucket(), command.rawFileKey())) {
                Files.copy(is, rawFile);
            }

            int duration = probeDuration(rawFile);
            int sourceHeight = probeHeight(rawFile);

            List<Resolution> resolutions = determineResolutions(sourceHeight);
            Encoder encoder = resolveEncoder();
            log.info("Transcoding contentId={} encoder={} resolutions={} parallelism={}",
                    command.contentId(), encoder, resolutions, properties.getParallelism());

            Path outputDir = workDir.resolve("hls");
            Files.createDirectories(outputDir);

            encodeVariants(rawFile, outputDir, resolutions);
            writeMasterPlaylist(outputDir, resolutions);

            String masterKey = uploadHlsFiles(outputDir, command.outputBucket(), command.outputPrefix());

            String resolutionStr = "[" + resolutions.stream()
                    .map(r -> "\"" + r.label + "\"")
                    .collect(java.util.stream.Collectors.joining(",")) + "]";

            log.info("Transcode complete contentId={} masterKey={}", command.contentId(), masterKey);
            return new TranscodeResult(masterKey, resolutionStr, duration);

        } catch (Exception e) {
            log.error("Transcode failed for contentId={}", command.contentId(), e);
            throw new RuntimeException("Transcode failed", e);
        } finally {
            if (workDir != null) {
                cleanupDir(workDir);
            }
        }
    }

    // Hàm tự tối ưu quá trình encode video, tận dụng GPU nếu có và chạy nhiều variant HLS song song
    private Encoder resolveEncoder() {
        String configured = properties.getEncoder() == null ? "auto" : properties.getEncoder().trim().toLowerCase();
        if ("libx264".equals(configured)) return Encoder.LIBX264;
        if ("nvenc".equals(configured)) {
            Encoder cached = chosenEncoder;
            return cached != null ? cached : Encoder.NVENC;
        }
        if ("amf".equals(configured)) {
            Encoder cached = chosenEncoder;
            return cached != null ? cached : Encoder.AMF;
        }

        Encoder cached = chosenEncoder;
        if (cached != null) return cached;
        synchronized (this) {
            if (chosenEncoder == null) {
                Encoder detected;
                if (probeNvenc()) {
                    detected = Encoder.NVENC;
                } else if (probeAmf()) {
                    detected = Encoder.AMF;
                } else {
                    detected = Encoder.LIBX264;
                }
                chosenEncoder = detected;
                log.info("Transcode encoder auto-detected: {}", chosenEncoder);
            }
            return chosenEncoder;
        }
    }

    private boolean probeNvenc() {
        return probeHardwareEncoder("h264_nvenc", "NVENC");
    }

    private boolean probeAmf() {
        return probeHardwareEncoder("h264_amf", "AMF");
    }

    private boolean probeHardwareEncoder(String codec, String name) {
        List<String> cmd = List.of(
                properties.getFfmpegPath(), "-hide_banner", "-loglevel", "error",
                "-f", "lavfi", "-i", "color=c=black:s=256x144:d=0.2",
                "-frames:v", "1", "-c:v", codec, "-f", "null", "-");
        Process process = null;
        try {
            process = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            if (!process.waitFor(30, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                log.warn("{} probe timed out, skipping", name);
                return false;
            }
            try (InputStream ignored = process.getInputStream()) {
                ignored.readAllBytes();
            }
            boolean available = process.exitValue() == 0;
            if (!available) {
                log.warn("{} probe exited with code {}, skipping", name, process.exitValue());
            }
            return available;
        } catch (Exception e) {
            log.warn("{} probe failed ({})", name, e.getMessage());
            if (process != null) process.destroyForcibly();
            return false;
        }
    }

    private void encodeVariants(Path input, Path outputDir, List<Resolution> resolutions) {
        int threads = Math.max(1, Math.min(properties.getParallelism(), resolutions.size()));
        if (threads == 1) {
            for (Resolution r : resolutions) {
                encodeVariant(input, outputDir, r);
            }
            return;
        }

        AtomicInteger counter = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads, runnable -> {
            Thread thread = new Thread(runnable, "transcode-variant-" + counter.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (Resolution r : resolutions) {
                futures.add(pool.submit(() -> {
                    try {
                        encodeVariant(input, outputDir, r);
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                }));
            }
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted while encoding variants", e);
                } catch (ExecutionException e) {
                    throw new RuntimeException("Variant encode failed", e.getCause());
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }

    private void encodeVariant(Path input, Path outputDir, Resolution r) {
        Encoder encoder = resolveEncoder();
        while (true) {
            try {
                runFfmpeg(input, outputDir, r, encoder);
                return;
            } catch (Exception e) {
                Encoder fallback = nextEncoder(encoder);
                if (fallback == null) {
                    throw new RuntimeException("ffmpeg failed for " + r.label, e);
                }
                log.warn("{} encode failed for {}, falling back to {}: {}",
                        encoder, r.label, fallback, e.getMessage());
                synchronized (this) {
                    if (chosenEncoder == encoder) {
                        chosenEncoder = fallback;
                    }
                }
                encoder = fallback;
            }
        }
    }

    private Encoder nextEncoder(Encoder current) {
        return switch (current) {
            case NVENC -> Encoder.AMF;
            case AMF -> Encoder.LIBX264;
            case LIBX264 -> null;
        };
    }

    private void runFfmpeg(Path input, Path outputDir, Resolution r, Encoder encoder) {
        try {
            Path variantDir = outputDir.resolve(r.label);
            if (Files.exists(variantDir)) {
                cleanupDir(variantDir);
            }
            Files.createDirectories(variantDir);

            List<String> cmd = buildCommand(input, variantDir, r, encoder);
            log.info("Running ffmpeg for {} [{}]: {}", r.label, encoder, String.join(" ", cmd));

            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.debug("ffmpeg [{}]: {}", r.label, line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new RuntimeException("ffmpeg exited with code " + exitCode + " for " + r.label);
            }
        } catch (Exception e) {
            throw new RuntimeException("ffmpeg failed for " + r.label, e);
        }
    }

    private List<String> buildCommand(Path input, Path variantDir, Resolution r, Encoder encoder) {
        List<String> cmd = new ArrayList<>();
        cmd.add(properties.getFfmpegPath());
        cmd.add("-hide_banner");
        cmd.add("-loglevel");
        cmd.add("error");
        cmd.add("-i");
        cmd.add(input.toString());
        cmd.add("-y");
        cmd.add("-vf");
        cmd.add("scale=-2:" + r.height);

        String bufsize = doubleBitrate(r.bitrate);
        if (encoder == Encoder.NVENC) {
            cmd.addAll(List.of(
                    "-c:v", "h264_nvenc",
                    "-preset", properties.getNvencPreset(),
                    "-rc", "vbr",
                    "-cq", String.valueOf(properties.getNvencCq()),
                    "-b:v", r.bitrate,
                    "-maxrate", r.bitrate,
                    "-bufsize", bufsize));
        } else if (encoder == Encoder.AMF) {
            cmd.addAll(List.of(
                    "-c:v", "h264_amf",
                    "-quality", "balanced",
                    "-rc", "vbr_peak",
                    "-b:v", r.bitrate,
                    "-maxrate", r.bitrate));
        } else {
            cmd.addAll(List.of(
                    "-c:v", "libx264",
                    "-preset", properties.getLibx264Preset(),
                    "-threads", String.valueOf(properties.getVariantThreads()),
                    "-b:v", r.bitrate,
                    "-maxrate", r.bitrate,
                    "-bufsize", bufsize));
        }

        cmd.addAll(List.of(
                "-pix_fmt", "yuv420p",
                "-c:a", "aac", "-b:a", "128k",
                "-hls_time", "6", "-hls_list_size", "0",
                "-hls_segment_filename", variantDir.resolve("segment_%03d.ts").toString(),
                "-f", "hls", variantDir.resolve("playlist.m3u8").toString()));
        return cmd;
    }

    private String doubleBitrate(String bitrate) {
        if (bitrate != null && bitrate.endsWith("k")) {
            try {
                int value = Integer.parseInt(bitrate.substring(0, bitrate.length() - 1));
                return (value * 2) + "k";
            } catch (NumberFormatException ignored) {
                return bitrate;
            }
        }
        return bitrate;
    }

    private void writeMasterPlaylist(Path outputDir, List<Resolution> resolutions) throws Exception {
        StringBuilder masterPlaylist = new StringBuilder("#EXTM3U\n");
        for (Resolution r : resolutions) {
            masterPlaylist.append(String.format(
                    "#EXT-X-STREAM-INF:BANDWIDTH=%d,RESOLUTION=%dx%d\n%s/playlist.m3u8\n",
                    r.bandwidthBps, r.width, r.height, r.label));
        }
        Files.writeString(outputDir.resolve("master.m3u8"), masterPlaylist.toString());
    }

    private String uploadHlsFiles(Path outputDir, String bucket, String prefix) throws Exception {
        try (Stream<Path> paths = Files.walk(outputDir)) {
            List<Path> files = paths.filter(Files::isRegularFile).toList();
            for (Path file : files) {
                String relativePath = outputDir.relativize(file).toString().replace("\\", "/");
                String objectKey = prefix + "/" + relativePath;
                String contentType = relativePath.endsWith(".m3u8")
                        ? "application/vnd.apple.mpegurl"
                        : "video/mp2t";

                int lastSlash = objectKey.lastIndexOf('/');
                String folder = lastSlash > 0 ? objectKey.substring(0, lastSlash) : "";
                String filename = lastSlash > 0 ? objectKey.substring(lastSlash + 1) : objectKey;

                try (FileInputStream fis = new FileInputStream(file.toFile())) {
                    fileStorageService.upload(bucket, folder, filename, fis, file.toFile().length(), contentType);
                }
            }
        }
        return prefix + "/master.m3u8";
    }

    private int probeDuration(Path file) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    properties.getFfprobePath(), "-v", "error", "-show_entries", "format=duration",
                    "-of", "default=noprint_wrappers=1:nokey=1", file.toString());
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes()).trim();
            process.waitFor();
            return (int) Double.parseDouble(output);
        } catch (Exception e) {
            log.warn("Failed to probe duration, defaulting to 0", e);
            return 0;
        }
    }

    private int probeHeight(Path file) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    properties.getFfprobePath(), "-v", "error", "-select_streams", "v:0",
                    "-show_entries", "stream=height",
                    "-of", "default=noprint_wrappers=1:nokey=1", file.toString());
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes()).trim();
            process.waitFor();
            return Integer.parseInt(output);
        } catch (Exception e) {
            log.warn("Failed to probe height, defaulting to 720", e);
            return 720;
        }
    }

    private List<Resolution> determineResolutions(int sourceHeight) {
        List<Resolution> available = List.of(
                new Resolution("480p", 854, 480, "1700k", 1_800_000),
                new Resolution("720p", 1280, 720, "3500k", 3_700_000),
                new Resolution("1080p", 1920, 1080, "6000k", 6_300_000)
        );
        return available.stream()
                .filter(r -> r.height <= sourceHeight)
                .toList()
                .isEmpty()
                        ? List.of(available.get(0))
                        : available.stream().filter(r -> r.height <= sourceHeight).toList();
    }

    private void cleanupDir(Path dir) {
        try (Stream<Path> paths = Files.walk(dir)) {
            paths.sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (Exception e) {
            log.warn("Failed to cleanup temp dir: {}", dir, e);
        }
    }

    private record Resolution(String label, int width, int height, String bitrate, int bandwidthBps) {}
}
