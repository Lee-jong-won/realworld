package jongwon.realworld.adapter.webapi.dto;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.tag.Tag;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleResponse(String slug,
                              String title,
                              String description,
                              String body,
                              List<String> tagList,
                              LocalDateTime createdAt,
                              LocalDateTime updatedAt,
                              boolean favorited,
                              int favoritesCount,
                              ProfileResponse authorProfileResponseResponse) {

    public static ArticleResponse of(Article article,
                                     boolean favorited,
                                     boolean following){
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
}

