package jongwon.realworld.application.comment.provided;

import jakarta.validation.constraints.NotNull;

public record CommentCreateRequest(@NotNull String body) {}
