package jongwon.realworld.application.article.provided;

import java.time.LocalDateTime;

public record ArticleSearchCondition(
    String tagName, String authorName, String favoritesName, ArticleCursor cursor, int limit) {

  public static ArticleSearchCondition of(
      String tagName,
      String authorName,
      String favoritesName,
      LocalDateTime cursorCreatedAt,
      Long cursorId,
      int limit) {
    return new ArticleSearchCondition(
        tagName, authorName, favoritesName, ArticleCursor.of(cursorCreatedAt, cursorId), limit);
  }
}
