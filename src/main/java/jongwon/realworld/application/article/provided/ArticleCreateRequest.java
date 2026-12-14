package jongwon.realworld.application.article.provided;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ArticleCreateRequest(
    @NotNull String title,
    @NotNull String description,
    @NotNull String body,
    List<String> tagList) {

    public ArticleCreateRequest {
        tagList = tagList == null ? List.of() : tagList;
    }

}
