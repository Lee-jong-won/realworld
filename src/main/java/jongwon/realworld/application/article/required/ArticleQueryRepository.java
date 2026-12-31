package jongwon.realworld.application.article.required;

import java.util.Optional;
import jongwon.realworld.application.article.provided.ArticleCursor;
import jongwon.realworld.application.article.provided.ArticleSearchCondition;
import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.member.Member;

public interface ArticleQueryRepository {
  ArticlePage findArticlePage(ArticleSearchCondition articleSearchCondition, Long viewerId);

  Optional<ArticleView> findArticleViewBySlug(String slug, Long viewerId);

  ArticlePage findFolloweeArticlePage(Member follower, ArticleCursor cursor, int limit);
}
