package jongwon.realworld.application.article.provided;

import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ArticleCursorPagingTest extends IntegrationTest {

    private static final LocalDateTime BASE =
            LocalDateTime.of(2026, 12, 14, 16, 45, 54, 849197000);

    private Article sameTimeLow;
    private Article sameTimeMiddle;
    private Article sameTimeHigh;
    private Article older;
    private Article newer;

    @BeforeEach
    void setUp(){
        prepareMemberRegister();
        prepareCursorPagingArticles();
    }

    @Test
    void findArticleViewsWithCursorPaging(){
        // 첫 페이지: 커서 없이 조회
        List<ArticleView> firstPage =
                articleFinder.findArticleViews(
                        ArticleSearchCondition.of(
                                null, null, null, null, null, 2
                        ),
                        member.getId()
                );

        assertThat(firstPage)
                .extracting(ArticleView::slug)
                .containsExactly(
                        newer.getSlug().getValue(),
                        sameTimeHigh.getSlug().getValue()
                );


        // 두 번째 페이지: 첫 페이지의 마지막 게시글을 커서로 사용
        List<ArticleView> secondPage =
                articleFinder.findArticleViews(
                        ArticleSearchCondition.of(
                                null,
                                null,
                                null,
                                firstPage.getLast().createdAt(),
                                sameTimeHigh.getId(),
                                2
                        ),
                        member.getId()
                );

        assertThat(secondPage)
                .extracting(ArticleView::slug)
                .containsExactly(
                        sameTimeMiddle.getSlug().getValue(),
                        sameTimeLow.getSlug().getValue()
                );

        // 세 번째 페이지: 남은 게시글은 한 건
        List<ArticleView> thirdPage =
                articleFinder.findArticleViews(
                        ArticleSearchCondition.of(
                                null,
                                null,
                                null,
                                secondPage.getLast().createdAt(),
                                sameTimeLow.getId(),
                                2
                        ),
                        member.getId()
                );

        assertThat(thirdPage)
                .extracting(ArticleView::slug)
                .containsExactly(older.getSlug().getValue());

        // 마지막 게시글 이후에는 빈 목록 반환
        List<ArticleView> fourthPage =
                articleFinder.findArticleViews(
                        ArticleSearchCondition.of(
                                null,
                                null,
                                null,
                                thirdPage.getLast().createdAt(),
                                older.getId(),
                                2
                        ),
                        member.getId()
                );

        assertThat(fourthPage).isEmpty();
    }

    private void prepareCursorPagingArticles(){
        newer = saveArticle("Newer", BASE.plusSeconds(1));

        sameTimeLow = saveArticle("Same Low", BASE);
        sameTimeMiddle = saveArticle("Same Middle", BASE);
        sameTimeHigh = saveArticle("Same High", BASE);

        older = saveArticle("Older", BASE.minusSeconds(1));

        entityManager.clear();
    }

    private Article saveArticle(String title, LocalDateTime createdAt) {
        Article article =
                new Article(title, "description", "body", member, Set.of());
        ReflectionTestUtils.setField(article, "createdAt", createdAt);

        entityManager.persist(article);
        entityManager.flush();

        return article;
    }
}
