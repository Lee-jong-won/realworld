package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.provided.member.LoginResult;
import jongwon.realworld.application.provided.member.MemberAuthenticator;
import jongwon.realworld.application.provided.member.MemberRegister;
import jongwon.realworld.domain.member.MemberInfoUpdateRequest;
import jongwon.realworld.domain.member.MemberLoginRequest;
import jongwon.realworld.domain.member.MemberRegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.ObjectMapper;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MemberApiTest {

    @Autowired
    MockMvcTester mvcTester;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    private MemberRegister memberRegister;

    @Autowired
    private MemberAuthenticator memberAuthenticator;

    @Test
    void register(){
        MemberRegisterRequest request = createMemberRegisterRequest();
        String requestJson = objectMapper.writeValueAsString(request);

        assertThat(mvcTester.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.email", value -> assertThat(value).isEqualTo(request.email()))
                .hasPathSatisfying("$.token", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(request.username()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull());
    }

    @Test
    void registerFailedDuplicateEmail(){
        memberRegister.register(createMemberRegisterRequest());

        MemberRegisterRequest request = createMemberRegisterRequest();
        String requestJson = objectMapper.writeValueAsString(request);

        MvcTestResult result = mvcTester.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void login(){
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
        memberRegister.register(memberRegisterRequest);

        MemberLoginRequest memberLoginRequest = new MemberLoginRequest(memberRegisterRequest.email(), memberRegisterRequest.password());
        String requestJson = objectMapper.writeValueAsString(memberLoginRequest);

        MvcTestResult result = mvcTester.get().uri("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.email", value -> assertThat(value).isEqualTo(memberRegisterRequest.email()))
                .hasPathSatisfying("$.token", value -> assertThat(value).isNotNull())
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(memberRegisterRequest.username()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull());
    }

    @Test
    void loginFailedEmailDoesNotExist(){
        MemberLoginRequest request = new MemberLoginRequest("notExistEmail@naver.com", "12345678");
        String requestJson = objectMapper.writeValueAsString(request);

        MvcTestResult result = mvcTester.get().uri("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void loginFailedWrongPassword(){
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
        memberRegister.register(memberRegisterRequest);

        MemberLoginRequest memberLoginRequest = new MemberLoginRequest(memberRegisterRequest.email(), memberRegisterRequest.password() + "wrong");
        String requestJson = objectMapper.writeValueAsString(memberLoginRequest);

        MvcTestResult result = mvcTester.get().uri("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void currentUser(){
        // 1. 회원 가입
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
        memberRegister.register(memberRegisterRequest);


        // 2. 로그인
        MemberLoginRequest memberLoginRequest = new MemberLoginRequest(memberRegisterRequest.email(),
                memberRegisterRequest.password());
        LoginResult loginResult = memberAuthenticator.login(memberLoginRequest);

        MvcTestResult result = mvcTester.get().uri("/api/user").header("Authorization", "Token " + loginResult.token())
                .exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.email", value -> assertThat(value).isEqualTo(memberRegisterRequest.email()))
                .hasPathSatisfying("$.token", value -> assertThat(value).isEqualTo("Token " + loginResult.token()))
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(memberRegisterRequest.username()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull());
    }

    @Test
    void updateUser(){
        // 1. 회원 가입
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
        memberRegister.register(memberRegisterRequest);

        // 2. 로그인
        MemberLoginRequest memberLoginRequest = new MemberLoginRequest(memberRegisterRequest.email(),
                memberRegisterRequest.password());
        LoginResult loginResult = memberAuthenticator.login(memberLoginRequest);


        MemberInfoUpdateRequest memberInfoUpdateRequest = new MemberInfoUpdateRequest(
                null,
                null,
                null,
                "https://i.stack.imgur.com/xHWG8.jpg",
                "My name is jongwon");
        String requestJson = objectMapper.writeValueAsString(memberInfoUpdateRequest);

        MvcTestResult result = mvcTester.put().uri("/api/user").header("Authorization", "Token " + loginResult.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
                .exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.email", value -> assertThat(value).isEqualTo(memberRegisterRequest.email()))
                .hasPathSatisfying("$.token", value -> assertThat(value).isEqualTo("Token " + loginResult.token()))
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(memberRegisterRequest.username()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isEqualTo(memberInfoUpdateRequest.bio()))
                .hasPathSatisfying("$.image", value -> assertThat(value).isEqualTo(memberInfoUpdateRequest.image()));
    }


}