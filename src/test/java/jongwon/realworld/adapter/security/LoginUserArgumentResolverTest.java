package jongwon.realworld.adapter.security;

import jongwon.realworld.application.member.required.MemberRepository;
import jongwon.realworld.application.member.required.TokenProvider;
import jongwon.realworld.domain.member.Email;
import jongwon.realworld.domain.member.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class LoginUserArgumentResolverTest{

  @Mock MemberRepository memberRepository;
  @Mock TokenProvider tokenProvider;

  @Mock MethodParameter methodParameter;

  @InjectMocks LoginUserArgumentResolver loginUserArgumentResolver;

  private MockHttpServletRequest request;
  private ServletWebRequest webRequest;

  @BeforeEach
  void setUp() {
    request = new MockHttpServletRequest();
    webRequest = new ServletWebRequest(request);
    request.addHeader("Authorization", "Token test-token");
  }

  @Test
  void authentication() throws Exception {
    String email = "jongwon@hwapyeong.com";
    Member member = mock(Member.class);

    given(tokenProvider.verifyToken("test-token")).willReturn(email);
    given(memberRepository.findByEmail(new Email(email)))
            .willReturn(Optional.of(member));

    Object argument =
        loginUserArgumentResolver.resolveArgument(
            methodParameter, null, webRequest, null);

    assertThat(argument).isSameAs(member);
  }

  @Test
  void authenticationFailNotExistMember() {
    String email = "jongwon@hwapyeong.com";

    given(tokenProvider.verifyToken("test-token")).willReturn(email);
    given(memberRepository.findByEmail(new Email(email)))
            .willReturn(Optional.empty());

    assertThatThrownBy(
            () -> loginUserArgumentResolver.resolveArgument(methodParameter, null, webRequest, null))
            .isInstanceOf(IllegalArgumentException.class);
  }
}
