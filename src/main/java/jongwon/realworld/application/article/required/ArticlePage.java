package jongwon.realworld.application.article.required;

import java.util.List;
import jongwon.realworld.application.article.provided.ArticleCursor;
import jongwon.realworld.application.article.required.query.ArticleView;

public record ArticlePage(
    List<ArticleView> articleViews, boolean hasNext, ArticleCursor nextCursor) {}
