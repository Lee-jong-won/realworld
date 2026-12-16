package jongwon.realworld.application.comment.provided;

import jongwon.realworld.application.comment.required.query.CommentView;
import jongwon.realworld.domain.comment.Comment;

import java.util.List;

public interface CommentFinder {

  Comment find(Long commentId);

  List<Comment> findByArticle(Long articleId);

  CommentView findCommentViewById(Long commentId, Long viewerId);

  List<CommentView> findCommentViewsByArticle(Long articleId, Long viewerId);
}
