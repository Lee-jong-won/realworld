package jongwon.realworld.application.article.provided;

import java.util.List;

public record ArticleCreateRequest(String title,
                                   String description,
                                   String body,
                                   List<String> tagList) {
}
