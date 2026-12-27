package com.example.backend_pj4.application.port.in.movie;

import com.example.backend_pj4.application.dto.movie.AdminPreviewResult;

public interface GetAdminPreviewUseCase {

    AdminPreviewResult previewMovie(String movieId, String userId);

    AdminPreviewResult previewEpisode(String movieId, String episodeId, String userId);
}
