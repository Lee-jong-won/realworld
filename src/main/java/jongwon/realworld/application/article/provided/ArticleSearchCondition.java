package jongwon.realworld.application.article.provided;

public record ArticleSearchCondition(String tagName,
                                     String authorName,
                                     String favoritesName,
                                     int offset,
                                     int limit) {
}
