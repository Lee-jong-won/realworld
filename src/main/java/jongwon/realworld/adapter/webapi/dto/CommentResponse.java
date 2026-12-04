package jongwon.realworld.adapter.webapi.dto;

import jongwon.realworld.domain.comment.Comment;

import java.time.LocalDateTime;
import java.util.List;

public record CommentResponse(Long id,
                              LocalDateTime createdAt,
                              LocalDateTime updatedAt,
                              String body,
                              ProfileResponse authorProfileResponseResponse) {

    public static CommentResponse of(Comment comment,
                                     boolean following){
        return new CommentResponse(
                comment.getId(),
                comment.getCreatedAt(),
                comment.getModifiedAt(),
                comment.getBody(),
                ProfileResponse.of(comment.getAuthor(), following)
                );
    }
}
