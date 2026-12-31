package jongwon.realworld.application.article.provided;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Set;
import jongwon.realworld.application.article.required.ArticlePage;
import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

public class ArticleCursorPagingTest extends IntegrationTest {

  private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 14, 16, 45, 54, 849197000);

  private Article sameTimeLow;
  private Article sameTimeMiddle;
  private Article sameTimeHigh;
  private Article older;
  private Article newer;

  @BeforeEach
  void setUp() {
    prepareMemberRegister();
    prepareCursorPagingArticles();
  }

  @Test
  void findArticleViewsWithCursorPaging() {
    // 첫 페이지: 커서 없이 조회
    ArticlePage firstPage =
        articleFinder.findArticlePage(
            ArticleSearchCondition.of(null, null, null, null, null, 2), member.getId());

    assertThat(firstPage.articleViews())
        .extracting(ArticleView::slug)
        .containsExactly(newer.getSlug().getValue(), sameTimeHigh.getSlug().getValue());
    assertThat(firstPage.hasNext()).isEqualTo(true);

    // 두 번째 페이지: 첫 페이지의 마지막 게시글을 커서로 사용
    ArticlePage secondPage =
        articleFinder.findArticlePage(
            ArticleSearchCondition.of(
                null,
                null,
                null,
                firstPage.articleViews().getLast().createdAt(),
                sameTimeHigh.getId(),
                2),
            member.getId());

    assertThat(secondPage.articleViews())
        .extracting(ArticleView::slug)
        .containsExactly(sameTimeMiddle.getSlug().getValue(), sameTimeLow.getSlug().getValue());
    assertThat(secondPage.hasNext()).isEqualTo(true);

    // 세 번째 페이지: 남은 게시글은 한 건
    ArticlePage thirdPage =
        articleFinder.findArticlePage(
            ArticleSearchCondition.of(
                null,
                null,
                null,
                secondPage.articleViews().getLast().createdAt(),
                sameTimeLow.getId(),
                2),
            member.getId());

    assertThat(thirdPage.articleViews())
        .extracting(ArticleView::slug)
        .containsExactly(older.getSlug().getValue());
    assertThat(thirdPage.hasNext()).isEqualTo(false);
  }

  private void prepareCursorPagingArticles() {
    newer = saveArticle("Newer", BASE.plusSeconds(1));

    sameTimeLow = saveArticle("Same Low", BASE);
    sameTimeMiddle = saveArticle("Same Middle", BASE);
    sameTimeHigh = saveArticle("Same High", BASE);

    older = saveArticle("Older", BASE.minusSeconds(1));

    entityManager.clear();
  }

  private Article saveArticle(String title, LocalDateTime createdAt) {
    Article article = new Article(title, "description", "body", member, Set.of());
    ReflectionTestUtils.setField(article, "createdAt", createdAt);

    entityManager.persist(article);
    entityManager.flush();

    return article;
  }
}
