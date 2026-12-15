package jongwon.realworld.application.article.provided;

import static jongwon.realworld.domain.article.ArticleFixture.createArticleCreateRequest;
import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintViolationException;
import jongwon.realworld.domain.InvalidAuthorException;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.DuplicateSlugException;
import jongwon.realworld.domain.article.Slug;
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
    Article article1 =
        articleRegister.write(member, createArticleCreateRequest("How to train dragon"));
    Article article2 =
        articleRegister.write(
            member,
            new ArticleCreateRequest("jongwon is great student", "description1", "body1", null));

    assertThat(article1.getId()).isNotNull();
    assertThat(article2.getId()).isNotNull();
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
            new ArticleModifyRequest(
                "How to train jongwon", article.getDescription(), article.getBody()));

    assertThat(article.getSlug()).isEqualTo(new Slug("how-to-train-jongwon"));
    assertThat(article.getTitle()).isEqualTo("How to train jongwon");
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
                    new ArticleModifyRequest(
                        "How to train jongwon", article.getDescription(), article.getBody())))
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
                    new ArticleModifyRequest(
                        article2.getTitle(), article1.getDescription(), article2.getBody())))
        .isInstanceOf(DuplicateSlugException.class);
  }

  @Test
  void modifyFailInvalidRequestValue() {
    Article article =
        articleRegister.write(member, createArticleCreateRequest("How to train dragon"));

    assertThatThrownBy(
            () ->
                articleRegister.modify(
                    member, "how-to-train-dragon", new ArticleModifyRequest(null, null, null)))
        .isInstanceOf(ConstraintViolationException.class);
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
