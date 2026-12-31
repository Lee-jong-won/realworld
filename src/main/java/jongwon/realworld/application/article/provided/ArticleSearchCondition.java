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
            int limit
    ) {
        ArticleCursor cursor =
                cursorCreatedAt == null && cursorId == null
                        ? null
                        : new ArticleCursor(cursorCreatedAt, cursorId);

        return new ArticleSearchCondition(
                tagName,
                authorName,
                favoritesName,
                cursor,
                limit
        );
    }


}
