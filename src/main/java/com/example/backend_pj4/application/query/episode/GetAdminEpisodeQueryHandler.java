package com.example.backend_pj4.application.query.episode;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend_pj4.application.dto.episode.EpisodeResult;
import com.example.backend_pj4.application.mapper.EpisodeResultMapper;
import com.example.backend_pj4.application.port.in.episode.GetAdminEpisodeQuery;
import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.repository.EpisodeRepository;

@Service
public class GetAdminEpisodeQueryHandler implements GetAdminEpisodeQuery {
    private final EpisodeRepository episodes;
    private final EpisodeResultMapper mapper;
    public GetAdminEpisodeQueryHandler(EpisodeRepository episodes, EpisodeResultMapper mapper) {
        this.episodes = episodes;
        this.mapper = mapper;
    }
    @Transactional(readOnly = true)
    public EpisodeResult execute(String id) {
        return mapper.toResult(episodes.findById(id).orElseThrow(() -> new CustomException(ErrorCode.RESOURCE_NOT_FOUND)));
    }
}
