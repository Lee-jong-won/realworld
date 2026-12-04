package jongwon.realworld.application.comment.provided;

import jongwon.realworld.domain.comment.Comment;

import java.util.List;

public interface CommentFinder {

    Comment find(Long commentId);
    List<Comment> findByArticle(Long articleId);

}
