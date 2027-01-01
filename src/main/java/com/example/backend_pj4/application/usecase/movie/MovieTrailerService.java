package com.example.backend_pj4.application.usecase.movie;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.backend_pj4.application.dto.movie.MovieResult;
import com.example.backend_pj4.application.mapper.MovieResultMapper;
import com.example.backend_pj4.application.port.in.movie.RemoveMovieTrailerUseCase;
import com.example.backend_pj4.application.port.in.movie.UploadMovieTrailerUseCase;
import com.example.backend_pj4.application.port.out.FileStorageService;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.MovieRepository;
import com.example.backend_pj4.infrastructure.config.properties.MinioProperties;

@Service
public class MovieTrailerService implements UploadMovieTrailerUseCase, RemoveMovieTrailerUseCase {
    private static final long MAX_SIZE_BYTES = 200L * 1024 * 1024;

    private final MovieRepository movieRepository;
    private final MovieResultMapper movieResultMapper;
    private final FileStorageService storage;
    private final MinioProperties minioProperties;
    private final TransactionTemplate transactionTemplate;

    public MovieTrailerService(MovieRepository movieRepository, MovieResultMapper movieResultMapper,
            FileStorageService storage, MinioProperties minioProperties, TransactionTemplate transactionTemplate) {
        this.movieRepository = movieRepository;
        this.movieResultMapper = movieResultMapper;
        this.storage = storage;
        this.minioProperties = minioProperties;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public MovieResult execute(String movieId, String filename, InputStream data, long size, String contentType) {
        String type = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        String extension = "video/mp4".equals(type) ? ".mp4" : "video/webm".equals(type) ? ".webm" : null;
        if (size <= 0 || size > MAX_SIZE_BYTES) throw new CustomException(ErrorCode.FILE_TOO_LARGE);
        if (extension == null || filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(extension)) {
            throw new CustomException(ErrorCode.INVALID_FILE_TYPE);
        }
        BufferedInputStream checked = new BufferedInputStream(data);
        checked.mark(16);
        try {
            byte[] signature = checked.readNBytes(12);
            checked.reset();
            boolean mp4 = ".mp4".equals(extension) && signature.length >= 8
                    && signature[4] == 'f' && signature[5] == 't' && signature[6] == 'y' && signature[7] == 'p';
            boolean webm = ".webm".equals(extension) && signature.length >= 4
                    && (signature[0] & 0xff) == 0x1a && (signature[1] & 0xff) == 0x45
                    && (signature[2] & 0xff) == 0xdf && (signature[3] & 0xff) == 0xa3;
            if (!mp4 && !webm) throw new CustomException(ErrorCode.INVALID_FILE_TYPE);
        } catch (IOException ex) {
            throw new CustomException(ErrorCode.INVALID_FILE_TYPE);
        }

        transactionTemplate.executeWithoutResult(status -> movieRepository.findById(movieId)
                .orElseThrow(() -> new CustomException(ErrorCode.MOVIE_NOT_FOUND)));
        String bucket = minioProperties.getBucketPublic();
        String key = storage.upload(bucket, "trailers/" + movieId, UUID.randomUUID() + extension,
                checked, size, type);
        String[] previousKey = new String[1];
        MovieResult result;
        try {
            result = transactionTemplate.execute(status -> {
                var movie = movieRepository.lockById(movieId)
                        .orElseThrow(() -> new CustomException(ErrorCode.MOVIE_NOT_FOUND));
                previousKey[0] = movie.getTrailerUrl();
                var saved = movieRepository.save(movie.toBuilder().trailerUrl(key).build());
                return movieResultMapper.toResult(saved);
            });
            if (result == null) throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        } catch (RuntimeException ex) {
            storage.delete(bucket, key);
            throw ex;
        }
        deleteManaged(previousKey[0], movieId);
        return result;
    }

    @Override
    public MovieResult execute(String movieId) {
        String[] previousKey = new String[1];
        MovieResult result = transactionTemplate.execute(status -> {
            var movie = movieRepository.lockById(movieId)
                    .orElseThrow(() -> new CustomException(ErrorCode.MOVIE_NOT_FOUND));
            previousKey[0] = movie.getTrailerUrl();
            var saved = movieRepository.save(movie.toBuilder().trailerUrl(null).build());
            return movieResultMapper.toResult(saved);
        });
        if (result == null) throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        deleteManaged(previousKey[0], movieId);
        return result;
    }

    private void deleteManaged(String value, String movieId) {
        if (value != null && value.startsWith("trailers/" + movieId + "/")
                && !value.contains("..") && !value.contains("://")) {
            storage.delete(minioProperties.getBucketPublic(), value);
        }
    }
}
