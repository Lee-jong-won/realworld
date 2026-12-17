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
