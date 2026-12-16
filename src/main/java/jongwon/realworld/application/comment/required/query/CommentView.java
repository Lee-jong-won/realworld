package jongwon.realworld.application.comment.required.query;

import java.time.LocalDateTime;

public record CommentView(Long id,
                          LocalDateTime createdAt,
                          LocalDateTime updatedAt,
                          String body,
                          String username,
                          String bio,
                          String image,
                          boolean following) {
}
