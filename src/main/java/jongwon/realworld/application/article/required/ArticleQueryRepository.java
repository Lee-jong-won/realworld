package jongwon.realworld.application.article.required;

import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

import java.util.List;
import java.util.Optional;

public interface ArticleQueryRepository {
  List<ArticleView> findArticleViews(String tagName, String authorName, String favoritesName, int offset, int limit, Long viewerId);
  Optional<ArticleView> findArticleViewBySlug(String slug, Long viewerId);
  List<ArticleView> findFolloweeArticleViews(Member follower, int offset, int limit);
}
