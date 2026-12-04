package jongwon.realworld.adapter.security;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.application.member.required.TokenProvider;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.MethodParameter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.method.support.ModelAndViewContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class LoginUserArgumentResolverTest {

    @Autowired
    LoginUserArgumentResolver loginUserArgumentResolver;

    @Autowired
    MemberRegister memberRegister;

    @Autowired
    TokenProvider tokenProvider;

    @MockitoBean
    private MethodParameter parameter;

    @MockitoBean
    private ModelAndViewContainer mavContainer;

    @MockitoBean
    private NativeWebRequest webRequest;

    @MockitoBean
    private WebDataBinderFactory binderFactory;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        webRequest = new ServletWebRequest(request, response);
    }

    @Test
    void authentication() throws Exception {
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
        String token = tokenProvider.createToken(member.getEmail().getAddress());

        request.addHeader("Authorization", "Token " + token);

        Object argument = loginUserArgumentResolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory);

        assertThat(argument).isInstanceOf(Member.class);
    }

    @Test
    void authenticationFailNotExistMember(){
        String token = tokenProvider.createToken("jongwon@hwapyeong.com");

        request.addHeader("Authorization", "Token " + token);

        assertThatThrownBy(() -> loginUserArgumentResolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory)).
                isInstanceOf(IllegalArgumentException.class);
    }

}