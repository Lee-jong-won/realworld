package jongwon.realworld.application.article.provided;

import jongwon.realworld.application.article.required.ArticlePage;
import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

public interface ArticleFinder {

  Article findBySlug(String slug);

  ArticleView findArticleViewBySlug(String slug, Long viewerId);

  ArticlePage findArticlePage(ArticleSearchCondition articleSearchCondition, Long viewerId);

  ArticlePage findFolloweeArticlePage(Member follower, ArticleCursor cursor, int limit);
}
