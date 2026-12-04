package jongwon.realworld.application.comment;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.comment.provided.CommentFinder;
import jongwon.realworld.application.comment.required.CommentRepository;
import jongwon.realworld.domain.comment.Comment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CommentQueryService implements CommentFinder {

    private final CommentRepository commentRepository;

    @Override
    public Comment find(Long commentId) {
        return commentRepository.findById(commentId).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 댓글 입니다. ID: " + commentId)
        );
    }

    @Override
    public List<Comment> findByArticle(Long articleId) {
        return commentRepository.findByArticleId(articleId);
    }

}
