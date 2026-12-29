package jongwon.realworld.application.article.required;

import java.util.List;
import java.util.Optional;
import jongwon.realworld.application.article.provided.ArticleSearchCondition;
import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.member.Member;

public interface ArticleQueryRepository {
  List<ArticleView> findArticleViews(ArticleSearchCondition articleSearchCondition, Long viewerId);

  Optional<ArticleView> findArticleViewBySlug(String slug, Long viewerId);

  List<ArticleView> findFolloweeArticleViews(Member follower, int offset, int limit);
}
