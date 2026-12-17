package jongwon.realworld.application.article;

import jongwon.realworld.application.article.provided.ArticleFinder;
import jongwon.realworld.application.article.provided.ArticleSearchCondition;
import jongwon.realworld.application.article.required.ArticleQueryRepository;
import jongwon.realworld.application.article.required.ArticleRepository;
import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.Slug;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleQueryService implements ArticleFinder {

  private final ArticleRepository articleRepository;
  private final ArticleQueryRepository articleQueryRepository;

  @Override
  public Article findBySlug(String slug) {
    return articleRepository
        .findBySlug(new Slug(slug))
        .orElseThrow(() -> new IllegalArgumentException("Article을 찾을 수 없습니다 Slug : " + slug));
  }

  @Override
  public ArticleView findArticleViewBySlug(String slug, Long viewerId) {
    return articleQueryRepository
        .findArticleViewBySlug(slug, viewerId)
        .orElseThrow(() -> new IllegalArgumentException("Article을 찾을 수 없습니다 Slug : " + slug));
  }

  @Override
  public List<ArticleView> findArticleViews(
          ArticleSearchCondition articleSearchCondition, Long viewerId) {
    return articleQueryRepository.findArticleViews(articleSearchCondition, viewerId);
  }

  @Override
  public List<ArticleView> findFolloweeArticleViews(Member follower, int offset, int limit) {
    return articleQueryRepository.findFolloweeArticleViews(follower, offset, limit);
  }
}
