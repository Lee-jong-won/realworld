package jongwon.realworld.adapter.webapi.dto;

import java.time.LocalDateTime;
import jongwon.realworld.application.comment.required.query.CommentView;

public record CommentResponse(
    Long id,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String body,
    ProfileResponse authorProfileResponseResponse) {

  public static CommentResponse of(CommentView commentView) {
    return new CommentResponse(
        commentView.id(),
        commentView.createdAt(),
        commentView.updatedAt(),
        commentView.body(),
        new ProfileResponse(
            commentView.username(),
            commentView.bio(),
            commentView.image(),
            commentView.following()));
  }
}
