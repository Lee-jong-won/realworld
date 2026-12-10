package jongwon.realworld.application.article.provided;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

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
    List<Article> articlesByOtherMemberFollowee = articleFinder.findFolloweeArticles(otherMember, 0, 3);

    assertThat(articlesOfMemberFollowee.size()).isEqualTo(2);
    assertThat(articlesByOtherMemberFollowee.size()).isEqualTo(0);
  }
}
