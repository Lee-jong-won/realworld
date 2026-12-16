package jongwon.realworld.application.comment.provided;

import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.application.comment.required.query.CommentView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.comment.Comment;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jongwon.realworld.domain.article.ArticleFixture.createArticleCreateRequest;
import static org.assertj.core.api.Assertions.*;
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
  
  @Test
  void findCommentViewById(){
    Comment comment = commentRegister.add(
            otherMember,
            article.getSlug().getValue(),
            new CommentCreateRequest("His name was my name too."));

    entityManager.flush();
    entityManager.clear();

    CommentView commentView = commentFinder.findCommentViewById(comment.getId(), member.getId());

    assertThat(commentView.body()).isEqualTo("His name was my name too.");
    assertThat(commentView.username()).isEqualTo("doori");
    assertThat(commentView.following()).isFalse();
  }

  @Test
  void findCommentViewsByArticle(){
    commentRegister.add(
            otherMember,
            article.getSlug().getValue(),
            new CommentCreateRequest("His name was my name too."));
    commentRegister.add(
            otherMember,
            article.getSlug().getValue(),
            new CommentCreateRequest("His name was my name"));

    List<CommentView> commentViews = commentFinder.findCommentViewsByArticle(article.getId(), member.getId());

    assertThat(commentViews.size()).isEqualTo(2);
  }
}
