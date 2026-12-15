package jongwon.realworld.application.comment.provided;

import static jongwon.realworld.domain.article.ArticleFixture.createArticleCreateRequest;
import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintViolationException;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.comment.Comment;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommentRegisterTest extends IntegrationTest {

  Article article;

  @BeforeEach
  void setUp() {
    prepareMemberRegister();
    prepareOtherMemberRegister();
    article = articleRegister.write(member, createArticleCreateRequest("How to train dragon"));
  }

  @Test
  void addComment() {
    Comment comment =
        commentRegister.add(
            otherMember,
            article.getSlug().getValue(),
            new CommentCreateRequest("His name was my name too."));

    assertThat(comment.getArticle()).isEqualTo(article);
    assertThat(comment.getAuthor()).isEqualTo(otherMember);
  }

  @Test
  void addCommentFailInvalidRequestValue() {
    assertThatThrownBy(
            () ->
                commentRegister.add(
                    otherMember, article.getSlug().getValue(), new CommentCreateRequest(null)))
        .isInstanceOf(ConstraintViolationException.class);
  }

  @Test
  void delete() {
    Comment comment =
        commentRegister.add(
            otherMember,
            article.getSlug().getValue(),
            new CommentCreateRequest("His name was my name too."));

    commentRegister.delete(otherMember, article.getSlug().getValue(), comment.getId());
  }

  @Test
  void deleteFailUnauthorized() {
    Comment comment =
        commentRegister.add(
            otherMember,
            article.getSlug().getValue(),
            new CommentCreateRequest("His name was my name too."));

    assertThatThrownBy(
        () -> commentRegister.delete(member, article.getSlug().getValue(), comment.getId()));
  }
}
