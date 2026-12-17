package jongwon.realworld.application.article.provided;

import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

import java.util.List;

public interface ArticleFinder {

  Article findBySlug(String slug);

  ArticleView findArticleViewBySlug(String slug, Long viewerId);

  List<ArticleView> findArticleViews(ArticleSearchCondition articleSearchCondition, Long viewerId);

  List<ArticleView> findFolloweeArticleViews(Member follower, int offset, int limit);
}
