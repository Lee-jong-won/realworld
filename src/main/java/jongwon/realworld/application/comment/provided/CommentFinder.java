package jongwon.realworld.application.comment.provided;

import java.util.List;
import jongwon.realworld.domain.comment.Comment;

public interface CommentFinder {

  Comment find(Long commentId);

  List<Comment> findByArticle(Long articleId);
}
