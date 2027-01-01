package com.example.backend_pj4.application.query.comment;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.application.dto.comment.AdminCommentResult;
import com.example.backend_pj4.application.mapper.CommentResultMapper;
import com.example.backend_pj4.application.port.in.comment.ListCommentsAdminQuery;
import com.example.backend_pj4.application.port.out.CommentLikeCounter;
import com.example.backend_pj4.common.pagination.PageQuery;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.domain.model.Comment;
import com.example.backend_pj4.domain.model.User;
import com.example.backend_pj4.domain.repository.CommentRepository;
import com.example.backend_pj4.domain.repository.UserRepository;
import com.example.backend_pj4.domain.repository.MovieRepository;
import com.example.backend_pj4.domain.repository.EpisodeRepository;
import com.example.backend_pj4.domain.model.Movie;
import com.example.backend_pj4.domain.model.Episode;
import com.example.backend_pj4.domain.repository.filter.CommentFilter;

/**
 * Danh sách bình luận cho màn kiểm duyệt.
 *
 * <p>Cố ý <b>không cache</b>: admin lọc theo đủ kiểu tổ hợp và lượt truy cập rất thấp, nên tỉ lệ
 * trúng cache gần như bằng không — cache ở đây chỉ tốn bộ nhớ và thêm một chỗ phải nhớ xoá.
 *
 * <p>Cũng <b>không dựng cây</b>: admin cần quét nhanh nội dung vi phạm trên nhiều phim, dựng cây
 * vừa vô dụng vừa bắt nạp thêm con cháu của từng dòng.
 */
@Service
public class ListCommentsAdminQueryHandler implements ListCommentsAdminQuery {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final CommentResultMapper commentResultMapper;
    private final CommentLikeCounter commentLikeCounter;
    private final MovieRepository movieRepository;
    private final EpisodeRepository episodeRepository;

    public ListCommentsAdminQueryHandler(CommentRepository commentRepository,
                                         UserRepository userRepository,
                                         CommentResultMapper commentResultMapper,
                                         CommentLikeCounter commentLikeCounter,
                                         MovieRepository movieRepository, EpisodeRepository episodeRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.commentResultMapper = commentResultMapper;
        this.commentLikeCounter = commentLikeCounter;
        this.movieRepository = movieRepository;
        this.episodeRepository = episodeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<AdminCommentResult> execute(String movieId, Boolean isApproved,
                                                  String search, boolean deleted, PageQuery query) {
        // episodeScoped = false: admin xem cả bình luận cấp phim lẫn bình luận từng tập.
        // rootOnly = false: danh sách phẳng, bình luận con cũng phải duyệt được.
        PageResult<Comment> page;
        if (deleted) {
            page = commentRepository.findDeletedForAdmin(movieId, search, query);
        } else {
            CommentFilter filter = new CommentFilter(movieId, null, false, false, isApproved, search);
            page = commentRepository.find(filter, query);
        }
        return mapPage(page);
    }

    private PageResult<AdminCommentResult> mapPage(PageResult<Comment> page) {
        if (page.items().isEmpty()) {
            return page.withItems(List.of());
        }

        List<String> ids = page.items().stream().map(Comment::getId).toList();
        Map<String, Long> deltas = commentLikeCounter.deltasOf(ids);
        Map<String, Movie> movies = movieRepository.findByIds(page.items().stream().map(Comment::getMovieId).distinct().toList())
                .stream().collect(Collectors.toMap(Movie::getId, Function.identity()));
        List<String> episodeIds = page.items().stream().map(Comment::getEpisodeId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<String, Episode> episodes = episodeIds.isEmpty() ? Map.of() : episodeRepository.findByIds(episodeIds)
                .stream().collect(Collectors.toMap(Episode::getId, Function.identity()));

        Map<String, User> authorsById = userRepository
                .findByIds(java.util.stream.Stream.concat(
                        page.items().stream().map(Comment::getUserId),
                        page.items().stream().map(Comment::getDeletedByUserId))
                        .filter(java.util.Objects::nonNull).distinct().toList())
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        return page.withItems(page.items().stream()
                .map(c -> commentResultMapper.toAdminResult(
                        c, authorsById.get(c.getUserId()), deltas.getOrDefault(c.getId(), 0L),
                        movies.get(c.getMovieId()), c.getEpisodeId() == null ? null : episodes.get(c.getEpisodeId()),
                        authorsById.get(c.getDeletedByUserId())))
                .toList());
    }
}
