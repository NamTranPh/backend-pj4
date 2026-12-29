package com.example.backend_pj4.presentation.movie.request;

import java.util.List;
import java.util.Set;

import com.example.backend_pj4.common.constants.enums.AgeRating;
import com.example.backend_pj4.common.constants.enums.AudioTrackType;
import com.example.backend_pj4.common.constants.enums.MovieType;
import com.example.backend_pj4.common.constants.enums.VideoQuality;
import com.example.backend_pj4.common.constants.enums.VideoStatus;
import com.example.backend_pj4.common.constants.enums.VideoVisibility;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

/** `duration` is measured in seconds for a single movie. */
public record UpdateMovieRequest(
        @Size(max = 255) String title,
        @Size(max = 255) String originalTitle,
        @Size(max = 5000) String description,
        Integer releaseYear,
        Integer duration,
        @Size(max = 255) String director,
        @Valid List<MovieActorAssignmentRequest> movieActors,
        @Size(max = 100) String country,
        @Size(max = 50) String language,
        @Size(max = 500) String trailerUrl,
        @Size(max = 500) String posterUrl,
        @Size(max = 500) String backdropUrl,
        MovieType movieType,
        Integer totalEpisodes,
        AgeRating ageRating,
        Set<VideoQuality> videoQualities,
        Set<AudioTrackType> audioTracks,
        Boolean isFeatured,
        Boolean isPremium,
        VideoStatus status,
        VideoVisibility visibility,
        List<String> genreIds
) {
}
