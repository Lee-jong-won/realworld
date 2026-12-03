package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.provided.member.LoginResult;
import jongwon.realworld.application.provided.member.MemberAuthenticator;
import jongwon.realworld.application.provided.member.MemberRegister;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberLoginRequest;
import jongwon.realworld.domain.member.MemberRegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FollowApiTest {

    @Autowired
    MockMvcTester mvcTester;

    @Autowired
    private MemberRegister memberRegister;

    @Autowired
    private MemberAuthenticator memberAuthenticator;

    Member member1;
    Member member2;
    LoginResult member1LoginResult;

    @BeforeEach
    void setUp(){
        // 1. 유저1 회원 가입
        MemberRegisterRequest memberRegisterRequest1 = createMemberRegisterRequest("jongwon", "jongwon@hwapyeong.com");
        member1 = memberRegister.register(memberRegisterRequest1);

        // 2. 유저2 회원 가입
        MemberRegisterRequest memberRegisterRequest2 = createMemberRegisterRequest("doori", "doori@hwapyeong.com");
        member2 = memberRegister.register(memberRegisterRequest2);

        // 3. 유저1 로그인
        MemberLoginRequest memberLoginRequest = new MemberLoginRequest(memberRegisterRequest1.email(),
                memberRegisterRequest1.password());
        member1LoginResult = memberAuthenticator.login(memberLoginRequest);
    }

    @Test
    void getProfile(){
        MvcTestResult result = mvcTester.get().uri("/api/profiles/doori")
                .header("Authorization", "Token " + member1LoginResult.token()).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(member2.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(false));
    }

    @Test
    void follow(){
        MvcTestResult result = mvcTester.post().uri("/api/profiles/doori/follow")
                .header("Authorization", "Token " + member1LoginResult.token()).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(member2.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(true));
    }

    @Test
    void unfollow(){
        mvcTester.post().uri("/api/profiles/doori/follow")
                .header("Authorization", "Token " + member1LoginResult.token()).exchange();

        MvcTestResult result = mvcTester.delete().uri("/api/profiles/doori/follow")
                .header("Authorization", "Token " + member1LoginResult.token()).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(member2.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.following", value -> assertThat(value).isEqualTo(false));
    }

}