package jongwon.realworld.application.article.required;

import java.util.List;
import java.util.Optional;
import jongwon.realworld.application.article.required.query.ArticleSummary;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

public interface ArticleQueryRepository {

  List<Article> findFolloweeArticles(Member follower, int offset, int limit);

  List<Article> findArticles(
      String tagName, String authorName, String favoritesName, int offset, int limit);

  Optional<ArticleSummary> findDetailBySlug(String slug, Long viewerId);
}
