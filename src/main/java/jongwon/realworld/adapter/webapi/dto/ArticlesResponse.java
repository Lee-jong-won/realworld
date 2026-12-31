package jongwon.realworld.adapter.webapi.dto;

import java.util.List;
import jongwon.realworld.application.article.provided.ArticleCursor;
import jongwon.realworld.application.article.required.ArticlePage;

public record ArticlesResponse(
    List<ArticleResponse> responses, int articleCount, boolean hasNext, ArticleCursor nextCursor) {
  public static ArticlesResponse of(ArticlePage page) {
    List<ArticleResponse> responses =
        page.articleViews().stream().map(ArticleResponse::of).toList();

    return new ArticlesResponse(responses, responses.size(), page.hasNext(), page.nextCursor());
  }
}
