package jongwon.realworld.application.comment.required;

import jongwon.realworld.application.comment.required.query.CommentView;

import java.util.List;
import java.util.Optional;

public interface CommentQueryRepository {

    Optional<CommentView> findCommentViewById(Long id, Long viewerId);
    List<CommentView> findCommentViewsByArticle(Long articleId, Long viewerId);
}
