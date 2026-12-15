package jongwon.realworld.adapter.webapi.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.tag.Tag;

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

  public static ArticleResponse of(Article article, boolean favorited, boolean following) {
    return new ArticleResponse(
        article.getSlug().getValue(),
        article.getTitle(),
        article.getDescription(),
        article.getBody(),
        article.getTags().stream().map(Tag::getName).toList(),
        article.getCreatedAt(),
        article.getModifiedAt(),
        favorited,
        article.getFavoriteCounts(),
        ProfileResponse.of(article.getAuthor(), following));
  }

  public static ArticleResponse of(ArticleView articleView){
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
            new ProfileResponse(articleView.authorName(), articleView.bio(), articleView.image(), articleView.following()));
  }
}
