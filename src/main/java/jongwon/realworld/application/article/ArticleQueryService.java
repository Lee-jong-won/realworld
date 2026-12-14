package jongwon.realworld.application.article;

import java.util.List;
import jongwon.realworld.application.article.provided.ArticleFinder;
import jongwon.realworld.application.article.required.ArticleQueryRepository;
import jongwon.realworld.application.article.required.ArticleRepository;
import jongwon.realworld.application.article.required.query.ArticleSummary;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.Slug;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.eclipse.jdt.internal.compiler.problem.ProblemSeverities.Optional;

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
  public ArticleSummary findDetailBySlug(String slug, Long viewerId) {
    return articleQueryRepository
            .findDetailBySlug(slug, viewerId)
            .orElseThrow(() -> new IllegalArgumentException("Article을 찾을 수 없습니다 Slug : " + slug));
  }

  @Override
  public List<Article> findFolloweeArticles(Member follower, int offset, int limit) {
    return articleQueryRepository.findFolloweeArticles(follower, offset, limit);
  }

  @Override
  public List<Article> findArticles(
      String tagName, String authorName, String favoritesName, int offset, int limit) {
    return articleQueryRepository.findArticles(tagName, authorName, favoritesName, offset, limit);
  }
}
