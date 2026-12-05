package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberRegisterRequest;
import jongwon.realworld.support.BaseWebApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FollowApiTest extends BaseWebApiTest {

    Member followee;

    @BeforeEach
    void setUp(){
        prepareLoginContext();

        // 또 다른 유저 회원 가입
        MemberRegisterRequest memberRegisterRequest2 = createMemberRegisterRequest("doori", "doori@hwapyeong.com");
        followee = memberRegister.register(memberRegisterRequest2);
    }

    @Test
    void getProfile(){
        MvcTestResult result = mvcTester.get().uri("/api/profiles/doori")
                .header(AUTHORIZATION, HEADER_PREFIX + token).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(followee.getUsername()))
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
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(followee.getUsername()))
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
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(followee.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(false));
    }

}