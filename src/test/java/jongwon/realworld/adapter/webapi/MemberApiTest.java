package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.domain.member.MemberInfoUpdateRequest;
import jongwon.realworld.domain.member.MemberLoginRequest;
import jongwon.realworld.domain.member.MemberRegisterRequest;
import jongwon.realworld.support.BaseWebApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MemberApiTest extends BaseWebApiTest {

    @Test
    void register(){
        // RequestBody 준비 및 api 실행
        MemberRegisterRequest request = createMemberRegisterRequest();
        String requestJson = objectMapper.writeValueAsString(request);
        MvcTestResult result = mvcTester.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson).exchange();

        assertThat(result)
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
        // 회원가입
        memberRegister.register(createMemberRegisterRequest());

        // RequestBody 준비 및 api 실행
        String requestJson = objectMapper.writeValueAsString(createMemberRegisterRequest());
        MvcTestResult result = mvcTester.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void login(){
        // 회원가입
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
        memberRegister.register(memberRegisterRequest);

        // RequestBody 준비 및 api 실행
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
        // RequestBody 준비 및 api 실행
        String requestJson = objectMapper.writeValueAsString(new MemberLoginRequest("notExistEmail@naver.com", "12345678"));
        MvcTestResult result = mvcTester.get().uri("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void loginFailedWrongPassword(){
        // 회원 가입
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
        prepareMemberRegister();
        prepareLogin();

        // RequestBody 준비 및 api 실행
        MvcTestResult result = mvcTester.get().uri("/api/user").header(AUTHORIZATION, HEADER_PREFIX + token)
                .exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.email", value -> assertThat(value).isEqualTo(member.getEmail().getAddress()))
                .hasPathSatisfying("$.token", value -> assertThat(value).isEqualTo(HEADER_PREFIX + token))
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(member.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull());
    }

    @Test
    void updateUser(){
        prepareMemberRegister();
        prepareLogin();

        // RequestBody 준비 및 api 실행
        MemberInfoUpdateRequest memberInfoUpdateRequest = new MemberInfoUpdateRequest(null, null, null,
                "https://i.stack.imgur.com/xHWG8.jpg",
                "My name is jongwon");
        String requestJson = objectMapper.writeValueAsString(memberInfoUpdateRequest);
        MvcTestResult result = mvcTester.put().uri("/api/user").header(AUTHORIZATION, HEADER_PREFIX + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
                .exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.email", value -> assertThat(value).isEqualTo(member.getEmail().getAddress()))
                .hasPathSatisfying("$.token", value -> assertThat(value).isEqualTo(HEADER_PREFIX + token))
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(member.getUsername()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isEqualTo(memberInfoUpdateRequest.bio()))
                .hasPathSatisfying("$.image", value -> assertThat(value).isEqualTo(memberInfoUpdateRequest.image()));
    }


}