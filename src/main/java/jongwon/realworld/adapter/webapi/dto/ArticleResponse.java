package jongwon.realworld.adapter.webapi.dto;

import java.time.LocalDateTime;
import java.util.List;
import jongwon.realworld.application.article.required.query.ArticleView;

public record ArticleResponse(
    String slug,
    String title,
    String description,
    String body,
    List<String> tagList,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    boolean favorited,
    long favoritesCount,
    ProfileResponse authorProfileResponseResponse) {

  public static ArticleResponse of(ArticleView articleView) {
    return new ArticleResponse(
        articleView.slug(),
        articleView.title(),
        articleView.description(),
        articleView.body(),
        articleView.tagList(),
        articleView.createdAt(),
        articleView.modifiedAt(),
        articleView.favorited(),
        articleView.favoritesCount(),
        new ProfileResponse(
            articleView.authorName(),
            articleView.bio(),
            articleView.image(),
            articleView.following()));
  }
}
