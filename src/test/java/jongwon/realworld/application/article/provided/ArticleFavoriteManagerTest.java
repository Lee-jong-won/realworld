package jongwon.realworld.application.article.provided;

import static jongwon.realworld.domain.article.ArticleFixture.createArticleCreateRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ArticleFavoriteManagerTest extends IntegrationTest {

  Article article;

  @BeforeEach
  void setUp() {
    prepareMemberRegister();
    prepareOtherMemberRegister();

    article = articleRegister.write(member, createArticleCreateRequest("How to train dragon"));

    entityManager.flush();
    entityManager.clear();
  }

  @Test
  void favorite() {
    article = articleFavoriteManager.favorite(member, article.getSlug().getValue());
    article = articleFavoriteManager.favorite(otherMember, article.getSlug().getValue());

    assertThat(article.getFavoriteCounts()).isEqualTo(2);
  }

  @Test
  void favoriteFailAlreadyFavorited() {
    article = articleFavoriteManager.favorite(otherMember, article.getSlug().getValue());

    assertThatThrownBy(
            () -> articleFavoriteManager.favorite(otherMember, article.getSlug().getValue()))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void unfavorite() {
    article = articleFavoriteManager.favorite(otherMember, article.getSlug().getValue());
    article = articleFavoriteManager.favorite(member, article.getSlug().getValue());

    assertThat(article.getFavoriteCounts()).isEqualTo(2);

    article = articleFavoriteManager.unfavorite(member, article.getSlug().getValue());

    assertThat(article.getFavoriteCounts()).isEqualTo(1);
  }
}
