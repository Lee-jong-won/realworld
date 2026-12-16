package jongwon.realworld.adapter.webapi.dto;

import jongwon.realworld.application.comment.required.query.CommentView;
import jongwon.realworld.domain.comment.Comment;

import java.time.LocalDateTime;

public record CommentResponse(
    Long id,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String body,
    ProfileResponse authorProfileResponseResponse) {

  public static CommentResponse of(Comment comment, boolean following) {
    return new CommentResponse(
        comment.getId(),
        comment.getCreatedAt(),
        comment.getModifiedAt(),
        comment.getBody(),
        ProfileResponse.of(comment.getAuthor(), following));
  }

  public static CommentResponse of(CommentView commentView){
    return new CommentResponse(
            commentView.id(),
            commentView.createdAt(),
            commentView.updatedAt(),
            commentView.body(),
            new ProfileResponse(
                    commentView.username(),
                    commentView.bio(),
                    commentView.image(),
                    commentView.following()
            )
    );
  }
}
