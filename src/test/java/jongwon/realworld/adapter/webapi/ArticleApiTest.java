package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.article.provided.ArticleCreateRequest;
import jongwon.realworld.application.article.provided.ArticleModifyRequest;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.support.BaseWebApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ArticleApiTest extends BaseWebApiTest {

    @BeforeEach
    void setUp(){
        prepareMemberRegister();
        prepareLogin();
        prepareOtherMemberRegister();
        prepareArticles();
    }

    @Test
    void getArticle(){
        MvcTestResult result = mvcTester.get().uri("/api/articles/hello-spring")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK);
    }

    @Test
    void getArticles(){
        MvcTestResult result = mvcTester.get().uri("/api/articles")
                .param("tagName", "spring")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.responseCount", value -> assertThat(value).isEqualTo(2));
    }

    @Test
    void feedArticles(){
        prepareFollowing();

        MvcTestResult result = mvcTester.get().uri("/api/articles/feed")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.responseCount", value -> assertThat(value).isEqualTo(2));
    }

    @Test
    void createArticle(){
        ArticleCreateRequest articleCreateRequest = new ArticleCreateRequest("Hello Spring4", "description", "body",
                List.of("spring", "aop", "jpa"));
        String requestJson = objectMapper.writeValueAsString(articleCreateRequest);

        MvcTestResult result = mvcTester.post().uri("/api/articles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK);
    }

    @Test
    void createArticleFailDuplicateTitle(){
        ArticleCreateRequest articleCreateRequest = new ArticleCreateRequest("Hello Spring3", "description", "body",
                List.of("spring", "aop", "jpa"));
        String requestJson = objectMapper.writeValueAsString(articleCreateRequest);

        MvcTestResult result = mvcTester.post().uri("/api/articles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void updateArticle(){
        ArticleModifyRequest articleModifyRequest = new ArticleModifyRequest("Hello Spring 4", "modified description", "modified body");
        String requestJson = objectMapper.writeValueAsString(articleModifyRequest);

        MvcTestResult result = mvcTester.put().uri("/api/articles/hello-spring")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.slug", value -> assertThat(value).isEqualTo("hello-spring-4"))
                .hasPathSatisfying("$.description", value -> assertThat(value).isEqualTo("modified description"))
                .hasPathSatisfying("$.body", value -> assertThat(value).isEqualTo("modified body"));
    }

    @Test
    void updateArticleFailInvalidAuthor(){
        ArticleModifyRequest articleModifyRequest = new ArticleModifyRequest("Hello Spring 4", "modified description", "modified body");
        String requestJson = objectMapper.writeValueAsString(articleModifyRequest);

        MvcTestResult result = mvcTester.put().uri("/api/articles/hello-spring3")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void deleteArticle(){
        MvcTestResult result = mvcTester.delete().uri("/api/articles/hello-spring")
                .contentType(MediaType.APPLICATION_JSON)
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void deleteArticleFailInvalidAuthor(){
        MvcTestResult result = mvcTester.delete().uri("/api/articles/hello-spring3")
                .contentType(MediaType.APPLICATION_JSON)
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.UNAUTHORIZED);
    }
    
    @Test
    void favoriteArticle() {
        MvcTestResult result = mvcTester.post().uri("/api/articles/hello-spring3/favorite")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                . hasPathSatisfying("$.favoritesCount", value -> assertThat(value).isEqualTo(1));

        result = mvcTester.post().uri("/api/articles/hello-spring3/favorite")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void unfavoriteArticle(){
        Article article = articleFavoriteManager.favorite(member, "hello-spring3");

        assertThat(article.getFavoriteCounts()).isEqualTo(1);

        MvcTestResult result = mvcTester.delete().uri("/api/articles/hello-spring3/favorite")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                . hasPathSatisfying("$.favoritesCount", value -> assertThat(value).isEqualTo(0));
    }


}
