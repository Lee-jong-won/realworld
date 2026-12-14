package jongwon.realworld.application.article.provided;

import static jongwon.realworld.domain.article.ArticleFixture.createArticleCreateRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jongwon.realworld.domain.InvalidAuthorException;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.DuplicateSlugException;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ArticleRegisterTest extends IntegrationTest {

  @BeforeEach
  void setUp() {
    prepareMemberRegister();
    prepareOtherMemberRegister();
  }

  @Test
  void write() {
    Article article =
        articleRegister.write(member, createArticleCreateRequest("How to train dragon"));

    assertThat(article.getId()).isNotNull();
  }

  @Test
  void writeFailDuplicateSlug() {
    articleRegister.write(member, createArticleCreateRequest("How to train dragon"));

    assertThatThrownBy(
            () ->
                articleRegister.write(
                    otherMember, createArticleCreateRequest("How to train dragon")))
        .isInstanceOf(DuplicateSlugException.class);
  }

  @Test
  void modify() {
    Article article =
        articleRegister.write(member, createArticleCreateRequest("How to train dragon"));

    article =
        articleRegister.modify(
            member,
            article.getSlug().getValue(),
            new ArticleModifyRequest("How to train jongwon", null, null));

    assertThat(article.getSlug()).isNotNull();
    assertThat(article.getTitle()).isNotNull();
  }

  @Test
  void modifyFailInvalidAuthor() {
    Article article =
        articleRegister.write(member, createArticleCreateRequest("How to train dragon"));

    entityManager.flush();
    entityManager.clear();

    assertThatThrownBy(
            () ->
                articleRegister.modify(
                    otherMember,
                    article.getSlug().getValue(),
                    new ArticleModifyRequest("How to train jongwon", null, null)))
        .isInstanceOf(InvalidAuthorException.class);
  }

  @Test
  void modifyFailAlreadyExistSlug() {
    Article article1 =
        articleRegister.write(member, createArticleCreateRequest("How to train dragon"));
    Article article2 =
        articleRegister.write(otherMember, createArticleCreateRequest("How to train jongwon"));

    assertThatThrownBy(
            () ->
                articleRegister.modify(
                    member,
                    article1.getSlug().getValue(),
                    new ArticleModifyRequest("How to train jongwon", null, null)))
        .isInstanceOf(DuplicateSlugException.class);
  }

  @Test
  void delete() {
    Article article =
        articleRegister.write(member, createArticleCreateRequest("How to train dragon"));

    entityManager.flush();
    entityManager.clear();

    articleRegister.delete(member, article.getSlug().getValue());

    entityManager.flush();
    entityManager.clear();
  }
}
