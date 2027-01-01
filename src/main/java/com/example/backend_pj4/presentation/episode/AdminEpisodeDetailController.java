package com.example.backend_pj4.presentation.episode;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.backend_pj4.application.dto.episode.EpisodeResult;
import com.example.backend_pj4.application.port.in.episode.GetAdminEpisodeQuery;
import com.example.backend_pj4.common.annotation.AuthRequired;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Episodes - Admin")
@AuthRequired
@RestController
@RequestMapping("/api/v1/admin/episodes")
public class AdminEpisodeDetailController {
    private final GetAdminEpisodeQuery query;
    public AdminEpisodeDetailController(GetAdminEpisodeQuery query) { this.query = query; }
    @Operation(summary = "Lấy chi tiết tập phim theo ID, gồm ID phim cha. Quyền truy cập: ADMIN.")
    @GetMapping("/{id}")
    public EpisodeResult detail(@PathVariable String id) { return query.execute(id); }
}
