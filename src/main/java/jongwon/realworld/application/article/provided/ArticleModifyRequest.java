package jongwon.realworld.application.article.provided;

import jakarta.validation.constraints.NotNull;

public record ArticleModifyRequest(
    @NotNull String title, @NotNull String description, @NotNull String body) {}
