package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.comment.provided.CommentCreateRequest;
import jongwon.realworld.support.BaseWebApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CommentApiTest extends BaseWebApiTest {

    @BeforeEach
    void setUp(){
        prepareMemberRegister();
        prepareLogin();
        prepareOtherMemberRegister();
        prepareArticles();
    }

    @Test
    void addCommentToArticle(){
        CommentCreateRequest commentCreateRequest = new CommentCreateRequest("GOOD3");
        String requestJson = objectMapper.writeValueAsString(commentCreateRequest);

        MvcTestResult result = mvcTester.post().uri("/api/articles/hello-spring/comments")
                .header(AUTHORIZATION, HEADER_PREFIX + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
                .exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK);
    }

    @Test
    void getCommentsFromAnArticle(){
        MvcTestResult result = mvcTester.get().uri("/api/articles/hello-spring/comments")
                .header(AUTHORIZATION, HEADER_PREFIX + token)
                .exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK);
    }

    @Test
    void deleteComment(){
        /* MvcTestResult result = mvcTester.delete().uri("/api/articles/hello-spring/comments/1")
                .header(AUTHORIZATION, HEADER_PREFIX + token)
                .exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.NO_CONTENT);*/
    }


}