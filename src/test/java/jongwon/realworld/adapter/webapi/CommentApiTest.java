package jongwon.realworld.adapter.webapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import jongwon.realworld.application.comment.provided.CommentCreateRequest;
import jongwon.realworld.domain.comment.Comment;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

class CommentApiTest extends IntegrationTest {

  @BeforeEach
  void setUp() {
    prepareMemberRegister();
    prepareLogin();
    prepareOtherMemberRegister();
    prepareArticles();
  }

  @Test
  void addCommentToArticle() {
    CommentCreateRequest commentCreateRequest = new CommentCreateRequest("GOOD3");
    String requestJson = objectMapper.writeValueAsString(commentCreateRequest);

    MvcTestResult result =
        mvcTester
            .post()
            .uri("/api/articles/hello-spring/comments")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestJson)
            .exchange();

    assertThat(result).apply(print()).hasStatus(HttpStatus.OK);
  }

  @Test
  void getCommentsFromAnArticle() {
    MvcTestResult result =
        mvcTester
            .get()
            .uri("/api/articles/hello-spring/comments")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result).apply(print()).hasStatus(HttpStatus.OK);
  }

  @Test
  void deleteComment() {
    Comment comment =
        commentRegister.add(member, "hello-spring", new CommentCreateRequest("comment33"));

    MvcTestResult result =
        mvcTester
            .delete()
            .uri("/api/articles/hello-spring/comments/" + comment.getId())
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result).apply(print()).hasStatus(HttpStatus.NO_CONTENT);
  }
}
