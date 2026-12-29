package jongwon.realworld.application.comment.provided;

import java.util.List;
import jongwon.realworld.application.comment.required.query.CommentView;
import jongwon.realworld.domain.comment.Comment;

public interface CommentFinder {

  Comment find(Long commentId);

  List<Comment> findByArticle(Long articleId);

  CommentView findCommentViewById(Long commentId, Long viewerId);

  List<CommentView> findCommentViewsByArticle(Long articleId, Long viewerId);
}
