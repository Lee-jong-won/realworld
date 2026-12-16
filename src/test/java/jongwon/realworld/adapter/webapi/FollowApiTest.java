package jongwon.realworld.adapter.webapi;

import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

class FollowApiTest extends IntegrationTest {

  @BeforeEach
  void setUp() {
    prepareMemberRegister();
    prepareLogin();
    prepareOtherMemberRegister();
  }

  @Test
  void getProfile() {
    prepareFollowing();

    MvcTestResult result =
        mvcTester
            .get()
            .uri("/api/profiles/doori")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result)
        .apply(print())
        .hasStatus(HttpStatus.OK)
        .bodyJson()
        .hasPathSatisfying(
            "$.username", value -> assertThat(value).isEqualTo(otherMember.getUsername()))
        .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
        .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
        .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(true));
  }

  @Test
  void follow() {
    MvcTestResult result =
        mvcTester
            .post()
            .uri("/api/profiles/doori/follow")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result)
        .apply(print())
        .hasStatus(HttpStatus.OK)
        .bodyJson()
        .hasPathSatisfying(
            "$.username", value -> assertThat(value).isEqualTo(otherMember.getUsername()))
        .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
        .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
        .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(true));
  }

  @Test
  void unfollow() {
    mvcTester
        .post()
        .uri("/api/profiles/doori/follow")
        .header(AUTHORIZATION, HEADER_PREFIX + token)
        .exchange();

    MvcTestResult result =
        mvcTester
            .delete()
            .uri("/api/profiles/doori/follow")
            .header(AUTHORIZATION, HEADER_PREFIX + token)
            .exchange();

    assertThat(result)
        .apply(print())
        .hasStatus(HttpStatus.OK)
        .bodyJson()
        .hasPathSatisfying(
            "$.username", value -> assertThat(value).isEqualTo(otherMember.getUsername()))
        .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
        .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
        .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(false));
  }
}
