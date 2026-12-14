package jongwon.realworld.application.article.provided;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import jongwon.realworld.application.article.required.query.ArticleSummary;
import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ArticleFinderTest extends IntegrationTest {

  @BeforeEach
  void setUp() {
    prepareMemberRegister();
    prepareOtherMemberRegister();
    prepareFollowing();
    prepareArticles();
  }

  @Test
  void findFolloweeArticles() {
    List<Article> articlesOfMemberFollowee = articleFinder.findFolloweeArticles(member, 0, 3);
    List<Article> articlesByOtherMemberFollowee =
        articleFinder.findFolloweeArticles(otherMember, 0, 3);

    assertThat(articlesOfMemberFollowee.size()).isEqualTo(2);
    assertThat(articlesByOtherMemberFollowee.size()).isEqualTo(0);
  }

  @Test
  void findDetailBySlug(){
    ArticleSummary articleSummary = articleFinder.findDetailBySlug("hello-spring", member.getId());

    // articleView 정보 검증
    ArticleView articleView = articleSummary.articleView();

    assertThat(articleView.getSlug()).isEqualTo("hello-spring");
    assertThat(articleView.getTitle()).isEqualTo("Hello Spring");
    assertThat(articleView.getBody()).isEqualTo("article body");
    assertThat(articleView.getFavoritesCount()).isEqualTo(2);

    assertThat(articleView.getAuthorName()).isEqualTo("jongwon");
    assertThat(articleView.getBio()).isEqualTo(null);

    // 개인화 데이터 검증
    assertThat(articleSummary.favorited()).isTrue();
    assertThat(articleSummary.following()).isFalse();
  }
}
