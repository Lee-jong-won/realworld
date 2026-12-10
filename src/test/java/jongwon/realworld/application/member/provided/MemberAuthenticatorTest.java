package jongwon.realworld.application.member.provided;

import jongwon.realworld.domain.member.MemberLoginRequest;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class MemberAuthenticatorTest extends IntegrationTest {

  @BeforeEach
  void setUp(){
    prepareMemberRegister();
  }

  @Test
  void login() {
    MemberLoginRequest memberLoginRequest =
        new MemberLoginRequest("jongwon@hwapyeong.com", "hwapyeong");

    LoginResult loginResult = memberAuthenticator.login(memberLoginRequest);

    assertThat(loginResult.member()).isNotNull();
    assertThat(loginResult.token()).isNotNull();
  }

  @Test
  void loginFailedEmailNotExist() {
    assertThatThrownBy(
            () ->
                memberAuthenticator.login(
                    new MemberLoginRequest("kukjin@realworld.app", "hwapeyong123")))
        .isInstanceOf(LoginFailedException.class);
  }

  @Test
  void loginFailedWrongPassword() {
    assertThatThrownBy(
            () ->
                memberAuthenticator.login(
                    new MemberLoginRequest(
                        "jongwon@hwapyeong.com",  "hwapyeong1234")))
        .isInstanceOf(LoginFailedException.class);
  }
}
