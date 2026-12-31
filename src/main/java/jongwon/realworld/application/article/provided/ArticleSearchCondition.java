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
        if ((cursorCreatedAt == null) != (cursorId == null)) {
            throw new IllegalArgumentException(
                    "cursorCreatedAt과 cursorId는 함께 전달해야 합니다."
            );
        }

        ArticleCursor cursor = cursorCreatedAt == null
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
