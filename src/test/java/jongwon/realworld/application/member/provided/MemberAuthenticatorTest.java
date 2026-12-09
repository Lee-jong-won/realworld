package jongwon.realworld.application.member.provided;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.transaction.Transactional;
import jongwon.realworld.domain.member.MemberLoginRequest;
import jongwon.realworld.domain.member.MemberRegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class MemberAuthenticatorTest {

  @Autowired MemberAuthenticator memberAuthenticator;

  @Autowired MemberRegister memberRegister;

  @Test
  void login() {
    MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
    memberRegister.register(memberRegisterRequest);

    MemberLoginRequest memberLoginRequest =
        new MemberLoginRequest(memberRegisterRequest.email(), memberRegisterRequest.password());
    LoginResult loginResult = memberAuthenticator.login(memberLoginRequest);

    assertThat(loginResult.member()).isNotNull();
    assertThat(loginResult.token()).isNotNull();
  }

  @Test
  void loginFailedEmailNotExist() {
    MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
    memberRegister.register(memberRegisterRequest);

    assertThatThrownBy(
            () ->
                memberAuthenticator.login(
                    new MemberLoginRequest("doori@realworld.app", "hwapeyong123")))
        .isInstanceOf(LoginFailedException.class);
  }

  @Test
  void loginFailedWrongPassword() {
    MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
    memberRegister.register(memberRegisterRequest);

    assertThatThrownBy(
            () ->
                memberAuthenticator.login(
                    new MemberLoginRequest(
                        memberRegisterRequest.email(), memberRegisterRequest.password() + "1234")))
        .isInstanceOf(LoginFailedException.class);
  }
}
