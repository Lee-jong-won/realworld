package jongwon.realworld.support;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.member.provided.LoginResult;
import jongwon.realworld.application.member.provided.MemberAuthenticator;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberLoginRequest;
import jongwon.realworld.domain.member.MemberRegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.ObjectMapper;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class BaseWebApiTest {

    protected static final String AUTHORIZATION = "Authorization";
    protected static final String HEADER_PREFIX = "Token ";

    @Autowired protected ObjectMapper objectMapper;
    @Autowired protected MockMvcTester mvcTester;
    @Autowired protected MemberRegister memberRegister;
    @Autowired protected MemberAuthenticator memberAuthenticator;

    protected String token;
    protected Member loginMember;

    protected void prepareLoginContext(){
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest("jongwon", "jongwon@hwapyeong.com");
        loginMember = memberRegister.register(memberRegisterRequest);

        MemberLoginRequest memberLoginRequest = new MemberLoginRequest(memberRegisterRequest.email(),
                memberRegisterRequest.password());
        LoginResult loginResult = memberAuthenticator.login(memberLoginRequest);

        loginMember = loginResult.member();
        token = loginResult.token();
    }
}
