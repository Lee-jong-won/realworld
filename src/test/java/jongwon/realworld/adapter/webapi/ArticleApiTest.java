package jongwon.realworld.adapter.webapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.stream.Stream;
import jongwon.realworld.adapter.webapi.dto.ArticleResponse;
import jongwon.realworld.adapter.webapi.dto.ArticlesResponse;
import jongwon.realworld.application.article.provided.ArticleCreateRequest;
import jongwon.realworld.application.article.provided.ArticleCursor;
import jongwon.realworld.application.article.provided.ArticleModifyRequest;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

class ArticleApiTest extends IntegrationTest {

  @BeforeEach
  void setUp() {
    prepareMemberRegister();
    prepareLogin();
    prepareOtherMemberRegister();
    prepareArticles();
  }

  @Test
  void getArticle() {
    MvcTestResult result =
        mvcTester
            .get()
            .uri("/api/articles/hello-spring")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result).apply(print()).hasStatus(HttpStatus.OK);
  }

  @Test
  void getArticles() throws UnsupportedEncodingException {
    // 첫 페이지: 커서 없이 요청
    MvcTestResult firstResult =
        mvcTester
            .get()
            .uri("/api/articles")
            .param("tagName", "spring")
            .param("limit", "1")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    ArticlesResponse firstPage =
        objectMapper.readValue(
            firstResult.getResponse().getContentAsString(), ArticlesResponse.class);

    assertThat(firstPage.responses()).hasSize(1);
    assertThat(firstPage.articleCount()).isEqualTo(1);
    assertThat(firstPage.hasNext()).isTrue();
    assertThat(firstPage.nextCursor()).isNotNull();
    assertThat(firstPage.nextCursor().id()).isNotNull();
    assertThat(firstPage.nextCursor().createdAt())
        .isEqualTo(firstPage.responses().getLast().createdAt());

    // 두 번째 페이지: 실제 응답에서 받은 커서를 전달
    ArticleCursor cursor = firstPage.nextCursor();

    MvcTestResult secondResult =
        mvcTester
            .get()
            .uri("/api/articles")
            .param("tagName", "spring")
            .param("limit", "1")
            .param("cursorCreatedAt", cursor.createdAt().toString())
            .param("cursorId", cursor.id().toString())
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(secondResult).hasStatus(HttpStatus.OK);

    ArticlesResponse secondPage =
        objectMapper.readValue(
            secondResult.getResponse().getContentAsString(), ArticlesResponse.class);

    assertThat(secondPage.responses()).hasSize(1);
    assertThat(secondPage.articleCount()).isEqualTo(1);
    assertThat(secondPage.hasNext()).isFalse();
    assertThat(secondPage.nextCursor()).isNull();

    // 두 페이지를 합치면 대상 게시글이 중복·누락 없이 조회된다.
    List<String> slugs =
        Stream.concat(firstPage.responses().stream(), secondPage.responses().stream())
            .map(ArticleResponse::slug)
            .toList();

    assertThat(slugs)
        .containsExactlyInAnyOrder("hello-spring2", "hello-spring3")
        .doesNotHaveDuplicates();
  }

  @Test
  void feedArticles() {
    prepareFollowing();

    MvcTestResult result =
        mvcTester
            .get()
            .uri("/api/articles/feed")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result)
        .apply(print())
        .hasStatus(HttpStatus.OK)
        .bodyJson()
        .hasPathSatisfying("$.articleCount", value -> assertThat(value).isEqualTo(2));
  }

  @Test
  void createArticle() {
    ArticleCreateRequest articleCreateRequest =
        new ArticleCreateRequest(
            "Hello Spring4", "description", "body", List.of("spring", "aop", "jpa"));
    String requestJson = objectMapper.writeValueAsString(articleCreateRequest);

    MvcTestResult result =
        mvcTester
            .post()
            .uri("/api/articles")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestJson)
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result).apply(print()).hasStatus(HttpStatus.OK);
  }

  @Test
  void updateArticle() {
    ArticleModifyRequest articleModifyRequest =
        new ArticleModifyRequest("Hello Spring 4", "modified description", "modified body");
    String requestJson = objectMapper.writeValueAsString(articleModifyRequest);

    MvcTestResult result =
        mvcTester
            .put()
            .uri("/api/articles/hello-spring")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestJson)
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result)
        .apply(print())
        .hasStatus(HttpStatus.OK)
        .bodyJson()
        .hasPathSatisfying("$.slug", value -> assertThat(value).isEqualTo("hello-spring-4"))
        .hasPathSatisfying(
            "$.description", value -> assertThat(value).isEqualTo("modified description"))
        .hasPathSatisfying("$.body", value -> assertThat(value).isEqualTo("modified body"));
  }

  @Test
  void deleteArticle() {
    MvcTestResult result =
        mvcTester
            .delete()
            .uri("/api/articles/hello-spring")
            .contentType(MediaType.APPLICATION_JSON)
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result).apply(print()).hasStatus(HttpStatus.NO_CONTENT);
  }

  @Test
  void favoriteArticle() {
    MvcTestResult result =
        mvcTester
            .post()
            .uri("/api/articles/hello-spring3/favorite")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result)
        .apply(print())
        .hasStatus(HttpStatus.OK)
        .bodyJson()
        .hasPathSatisfying("$.favoritesCount", value -> assertThat(value).isEqualTo(1));

    result =
        mvcTester
            .post()
            .uri("/api/articles/hello-spring3/favorite")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result).apply(print()).hasStatus(HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @Test
  void unfavoriteArticle() {
    Article article = articleFavoriteManager.favorite(member, "hello-spring3");

    assertThat(article.getFavoriteCounts()).isEqualTo(1);

    MvcTestResult result =
        mvcTester
            .delete()
            .uri("/api/articles/hello-spring3/favorite")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result)
        .apply(print())
        .hasStatus(HttpStatus.OK)
        .bodyJson()
        .hasPathSatisfying("$.favoritesCount", value -> assertThat(value).isEqualTo(0));
  }
}
