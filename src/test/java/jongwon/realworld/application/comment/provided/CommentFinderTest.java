package jongwon.realworld.application.comment.provided;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.comment.Comment;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jongwon.realworld.domain.article.ArticleFixture.createArticleCreateRequest;
import static org.assertj.core.api.Assertions.assertThat;

class CommentFinderTest extends IntegrationTest {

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
  void findByArticle() {
    commentRegister.add(
        otherMember,
        article.getSlug().getValue(),
        new CommentCreateRequest("His name was my name too."));
    commentRegister.add(
        otherMember,
        article.getSlug().getValue(),
        new CommentCreateRequest("His name was my name"));

    entityManager.flush();
    entityManager.clear();

    List<Comment> comments = commentFinder.findByArticle(article.getId());

    assertThat(comments.size()).isEqualTo(2);
  }
}
