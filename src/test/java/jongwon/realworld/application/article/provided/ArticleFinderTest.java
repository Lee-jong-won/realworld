package jongwon.realworld.application.article.provided;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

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
  void findBySlug(){
    Article article = articleFinder.findBySlug("hello-spring");
  }

  @Test
  void findDetailBySlug() {

    ArticleView articleView = articleFinder.findArticleViewBySlug("hello-spring", member.getId());

    // articleView 정보 검증
    assertThat(articleView.slug()).isEqualTo("hello-spring");
    assertThat(articleView.title()).isEqualTo("Hello Spring");
    assertThat(articleView.body()).isEqualTo("article body");
    assertThat(articleView.favoritesCount()).isEqualTo(2);

    assertThat(articleView.authorName()).isEqualTo("jongwon");
    assertThat(articleView.bio()).isEqualTo(null);

    // 개인화 데이터 검증
    assertThat(articleView.favorited()).isTrue();
    assertThat(articleView.following()).isFalse();
  }



}
