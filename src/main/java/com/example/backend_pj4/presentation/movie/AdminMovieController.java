package com.example.backend_pj4.presentation.movie;

import java.io.IOException;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend_pj4.application.command.movie.CreateMovieCommand;
import com.example.backend_pj4.application.command.movie.UpdateMovieCommand;
import com.example.backend_pj4.application.dto.media.MediaUploadResult;
import com.example.backend_pj4.application.dto.movie.AdminPreviewResult;
import com.example.backend_pj4.application.dto.movie.MovieDetailResult;
import com.example.backend_pj4.application.dto.movie.MovieResult;
import com.example.backend_pj4.application.dto.movie.AdminMovieStatisticsResult;
import com.example.backend_pj4.application.port.in.movie.CreateMovieUseCase;
import com.example.backend_pj4.application.port.in.movie.DeleteMovieUseCase;
import com.example.backend_pj4.application.port.in.movie.GetAdminPreviewUseCase;
import com.example.backend_pj4.application.port.in.movie.GetMovieByIdUseCase;
import com.example.backend_pj4.application.port.in.movie.ListMoviesQuery;
import com.example.backend_pj4.application.port.in.movie.GetAdminMovieStatisticsQuery;
import com.example.backend_pj4.application.port.in.movie.PublishMovieUseCase;
import com.example.backend_pj4.application.port.in.movie.RestoreMovieUseCase;
import com.example.backend_pj4.application.port.in.movie.UpdateMovieUseCase;
import com.example.backend_pj4.application.port.in.movie.UploadMoviePreviewImageUseCase;
import com.example.backend_pj4.application.port.in.movie.UploadMovieTrailerUseCase;
import com.example.backend_pj4.application.port.in.movie.RemoveMovieTrailerUseCase;
import com.example.backend_pj4.common.annotation.AuthRequired;
import com.example.backend_pj4.common.annotation.AuthResultUser;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.repository.filter.MovieFilter;
import com.example.backend_pj4.presentation.common.request.PageableFactory;
import com.example.backend_pj4.presentation.movie.request.CreateMovieRequest;
import com.example.backend_pj4.presentation.movie.request.RequestAdminMovieDto;
import com.example.backend_pj4.presentation.movie.request.UpdateMovieRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Movies - Admin")
@AuthRequired
@RestController
@RequestMapping("/api/v1/admin/movies")
public class AdminMovieController {

        private final CreateMovieUseCase createMovieUseCase;
        private final UpdateMovieUseCase updateMovieUseCase;
        private final GetMovieByIdUseCase getMovieByIdUseCase;
        private final ListMoviesQuery listMoviesQuery;
        private final DeleteMovieUseCase deleteMovieUseCase;
        private final RestoreMovieUseCase restoreMovieUseCase;
        private final UploadMoviePreviewImageUseCase uploadMoviePreviewImageUseCase;
        private final UploadMovieTrailerUseCase uploadMovieTrailerUseCase;
        private final RemoveMovieTrailerUseCase removeMovieTrailerUseCase;
        private final PublishMovieUseCase publishMovieUseCase;
        private final GetAdminPreviewUseCase getAdminPreviewUseCase;
        private final GetAdminMovieStatisticsQuery getAdminMovieStatisticsQuery;

        public AdminMovieController(
                        CreateMovieUseCase createMovieUseCase,
                        UpdateMovieUseCase updateMovieUseCase,
                        GetMovieByIdUseCase getMovieByIdUseCase,
                        ListMoviesQuery listMoviesQuery,
                        DeleteMovieUseCase deleteMovieUseCase,
                        RestoreMovieUseCase restoreMovieUseCase,
                        UploadMoviePreviewImageUseCase uploadMoviePreviewImageUseCase,
                        UploadMovieTrailerUseCase uploadMovieTrailerUseCase,
                        RemoveMovieTrailerUseCase removeMovieTrailerUseCase,
                        PublishMovieUseCase publishMovieUseCase,
                        GetAdminPreviewUseCase getAdminPreviewUseCase,
                        GetAdminMovieStatisticsQuery getAdminMovieStatisticsQuery) {
                this.createMovieUseCase = createMovieUseCase;
                this.updateMovieUseCase = updateMovieUseCase;
                this.getMovieByIdUseCase = getMovieByIdUseCase;
                this.listMoviesQuery = listMoviesQuery;
                this.deleteMovieUseCase = deleteMovieUseCase;
                this.restoreMovieUseCase = restoreMovieUseCase;
                this.uploadMoviePreviewImageUseCase = uploadMoviePreviewImageUseCase;
                this.uploadMovieTrailerUseCase = uploadMovieTrailerUseCase;
                this.removeMovieTrailerUseCase = removeMovieTrailerUseCase;
                this.publishMovieUseCase = publishMovieUseCase;
                this.getAdminPreviewUseCase = getAdminPreviewUseCase;
                this.getAdminMovieStatisticsQuery = getAdminMovieStatisticsQuery;
        }

        @Operation(summary = "Upload ảnh Poster cho phim. Quyền truy cập: ADMIN.")
        @PostMapping(value = "/posters", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<MediaUploadResult> uploadPoster(
                        @RequestParam("file") MultipartFile file) throws IOException {
                if (file == null || file.isEmpty()) {
                        throw new CustomException(ErrorCode.BAD_REQUEST);
                }
                MediaUploadResult result = uploadMoviePreviewImageUseCase.execute(
                                "poster",
                                file.getOriginalFilename(),
                                file.getInputStream(),
                                file.getSize(),
                                file.getContentType());
                return ResponseEntity.ok(result);
        }

        @Operation(summary = "Upload ảnh Backdrop (banner ngang) cho phim. Quyền truy cập: ADMIN.")
        @PostMapping(value = "/backdrops", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<MediaUploadResult> uploadBackdrop(
                        @RequestParam("file") MultipartFile file) throws IOException {
                if (file == null || file.isEmpty()) {
                        throw new CustomException(ErrorCode.BAD_REQUEST);
                }
                MediaUploadResult result = uploadMoviePreviewImageUseCase.execute(
                                "backdrop",
                                file.getOriginalFilename(),
                                file.getInputStream(),
                                file.getSize(),
                                file.getContentType());
                return ResponseEntity.ok(result);
        }

        @Operation(summary = "Tải trailer MP4/WebM (tối đa 200 MiB) cho phim. Quyền truy cập: ADMIN.")
        @PostMapping(value = "/{id}/trailer", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<MovieResult> uploadTrailer(@PathVariable String id,
                        @RequestParam("file") MultipartFile file) throws IOException {
                if (file == null || file.isEmpty()) throw new CustomException(ErrorCode.BAD_REQUEST);
                return ResponseEntity.ok(uploadMovieTrailerUseCase.execute(id, file.getOriginalFilename(),
                                file.getInputStream(), file.getSize(), file.getContentType()));
        }

        @Operation(summary = "Gỡ trailer của phim. Quyền truy cập: ADMIN.")
        @DeleteMapping("/{id}/trailer")
        public ResponseEntity<MovieResult> removeTrailer(@PathVariable String id) {
                return ResponseEntity.ok(removeMovieTrailerUseCase.execute(id));
        }

        @Operation(summary = "Tạo phim mới. Quyền truy cập: ADMIN.")
        @PostMapping
        public ResponseEntity<MovieResult> create(
                        @Valid @RequestBody CreateMovieRequest request,
                        @AuthResultUser UserDetails userDetails) {
                java.util.List<com.example.backend_pj4.application.command.actor.MovieActorAssignmentCommand> movieActors = request
                                .movieActors() != null
                                                ? request.movieActors().stream()
                                                                .map(a -> new com.example.backend_pj4.application.command.actor.MovieActorAssignmentCommand(
                                                                                a.actorId(), a.characterName(),
                                                                                a.orderIndex()))
                                                                .toList()
                                                : java.util.Collections.emptyList();

                MovieResult result = createMovieUseCase.execute(new CreateMovieCommand(
                                request.title(), request.originalTitle(), request.description(),
                                request.releaseYear(), request.duration(), request.director(),
                                movieActors, request.country(), request.language(),
                                null, request.posterUrl(), request.backdropUrl(),
                                request.movieType(), request.totalEpisodes(),
                                request.ageRating(), request.videoQualities(), request.audioTracks(),
                                request.genreIds(), userDetails.getUsername()));
                return ResponseEntity.status(HttpStatus.CREATED).body(result);
        }

        @Operation(summary = "Cập nhật thông tin phim theo ID. Quyền truy cập: ADMIN.")
        @PatchMapping("/{id}")
        public ResponseEntity<MovieResult> update(
                        @PathVariable String id,
                        @Valid @RequestBody UpdateMovieRequest request) {
                java.util.List<com.example.backend_pj4.application.command.actor.MovieActorAssignmentCommand> movieActors = request
                                .movieActors() != null
                                                ? request.movieActors().stream()
                                                                .map(a -> new com.example.backend_pj4.application.command.actor.MovieActorAssignmentCommand(
                                                                                a.actorId(), a.characterName(),
                                                                                a.orderIndex()))
                                                                .toList()
                                                : null;

                MovieResult result = updateMovieUseCase.execute(new UpdateMovieCommand(
                                id, request.title(), request.originalTitle(), request.description(),
                                request.releaseYear(), request.duration(), request.director(),
                                movieActors, request.country(), request.language(),
                                null, request.posterUrl(), request.backdropUrl(),
                                request.movieType(), request.totalEpisodes(),
                                request.ageRating(), request.videoQualities(), request.audioTracks(),
                                request.isFeatured(), request.isPremium(), request.status(),
                                request.visibility(), request.genreIds()));
                return ResponseEntity.ok(result);
        }

        @Operation(summary = "Lấy chi tiết phim cho quản trị viên theo Slug. Quyền truy cập: ADMIN.")
        @GetMapping("/{slug}")
        public ResponseEntity<MovieDetailResult> getBySlug(@PathVariable String slug) {
                return ResponseEntity.ok(getMovieByIdUseCase.execute(slug));
        }

        @Operation(summary = "Xem trước video phim cho quản trị viên (RAW trước transcode, HLS sau transcode). Quyền truy cập: ADMIN.")
        @GetMapping("/{id}/preview")
        public ResponseEntity<AdminPreviewResult> preview(
                        @PathVariable String id,
                        @AuthResultUser UserDetails userDetails) {
                return ResponseEntity.ok(getAdminPreviewUseCase.previewMovie(id, userDetails.getUsername()));
        }

        @Operation(summary = "Lấy thống kê tổng quan phim, không tính phim đã xóa mềm. Quyền truy cập: ADMIN.")
        @GetMapping("/statistics")
        public ResponseEntity<AdminMovieStatisticsResult> getStatistics() {
                return ResponseEntity.ok(getAdminMovieStatisticsQuery.execute());
        }

        @Operation(summary = "Lấy danh sách tất cả phim (bao gồm nháp/ẩn) cho quản trị viên. Quyền truy cập: ADMIN.")
        @GetMapping
        public PageResult<MovieResult> list(@ParameterObject @ModelAttribute RequestAdminMovieDto query) {
                return listMoviesQuery.execute(
                                new MovieFilter(query.search(), query.getType(), query.getStatus(), query.getGenreId(),
                                                query.getYear(), query.getCountry(),
                                                query.getAgeRating(), query.getQuality(), query.getAudioTrack(), false),
                                PageableFactory.create(query, ListMoviesQuery.SORTABLE, ListMoviesQuery.DEFAULT_SORT));
        }

        @Operation(summary = "Xóa mềm phim theo ID. Quyền truy cập: ADMIN.")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable String id) {
                deleteMovieUseCase.execute(id);
                return ResponseEntity.ok().build();
        }

        @Operation(summary = "Khôi phục phim đã xóa theo ID. Quyền truy cập: ADMIN.")
        @PatchMapping("/{id}/restore")
        public ResponseEntity<MovieResult> restore(@PathVariable String id) {
                return ResponseEntity.ok(restoreMovieUseCase.execute(id));
        }

        @Operation(summary = "Xuất bản phim. Phim lẻ: trigger transcode nếu chưa có. Phim bộ: chuyển READY nếu có tập đã sẵn sàng. Quyền truy cập: ADMIN.")
        @PostMapping("/{id}/publish")
        public ResponseEntity<MovieResult> publish(@PathVariable String id) {
                return ResponseEntity.ok(publishMovieUseCase.execute(id));
        }
}
