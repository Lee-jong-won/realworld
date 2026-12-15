package jongwon.realworld.application.article.required.query;

import java.time.LocalDateTime;
import java.util.List;


public record ArticleView(String slug,
                          String title,
                          String description,
                          String body,
                          List<String> tagList,
                          LocalDateTime createdAt,
                          LocalDateTime modifiedAt,
                          boolean favorited,
                          long favoritesCount,
                          String authorName,
                          String bio,
                          String image,
                          boolean following) {
}
