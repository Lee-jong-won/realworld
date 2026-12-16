package jongwon.realworld.application.comment;

import jongwon.realworld.application.comment.required.CommentQueryRepository;
import jongwon.realworld.application.comment.required.query.CommentView;
import jongwon.realworld.application.comment.provided.CommentFinder;
import jongwon.realworld.application.comment.required.CommentRepository;
import jongwon.realworld.domain.comment.Comment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentQueryService implements CommentFinder {

  private final CommentRepository commentRepository;
  private final CommentQueryRepository commentQueryRepository;

  @Override
  public Comment find(Long commentId) {
    return commentRepository
        .findById(commentId)
        .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 댓글 입니다. ID: " + commentId));
  }

  @Override
  public List<Comment> findByArticle(Long articleId) {
    return commentRepository.findByArticleId(articleId);
  }

  @Override
  public CommentView findCommentViewById(Long commentId, Long viewerId) {
    return commentQueryRepository.findCommentViewById(commentId, viewerId).orElseThrow(
            () -> new IllegalArgumentException("존재하지 않는 댓글 입니다. ID: " + commentId)
    );
  }

  @Override
  public List<CommentView> findCommentViewsByArticle(Long articleId, Long viewerId) {
    return commentQueryRepository.findCommentViewsByArticle(articleId, viewerId);
  }
}
