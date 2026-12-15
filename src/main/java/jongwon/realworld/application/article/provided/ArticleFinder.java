package jongwon.realworld.application.article.provided;

import java.util.List;

import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

public interface ArticleFinder {

  Article findBySlug(String slug);

  ArticleView findArticleViewBySlug(String slug, Long viewerId);

  List<Article> findFolloweeArticles(Member follower, int offset, int limit);

  List<Article> findArticles(
      String tagName, String authorName, String favoritesName, int offset, int limit);
}
