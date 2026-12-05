package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.support.BaseWebApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FollowApiTest extends BaseWebApiTest {

    @BeforeEach
    void setUp(){
        prepareMemberRegister();
        prepareLogin();
        prepareOtherMemberRegister();
    }

    @Test
    void getProfile(){
        MvcTestResult result = mvcTester.get().uri("/api/profiles/doori")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(otherMember.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(false));
    }

    @Test
    void follow(){
        MvcTestResult result = mvcTester.post().uri("/api/profiles/doori/follow")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(otherMember.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(true));
    }

    @Test
    void unfollow(){
        mvcTester.post().uri("/api/profiles/doori/follow")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        MvcTestResult result = mvcTester.delete().uri("/api/profiles/doori/follow")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(otherMember.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(false));
    }

}