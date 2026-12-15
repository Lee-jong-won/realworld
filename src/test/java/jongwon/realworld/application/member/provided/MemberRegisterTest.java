package jongwon.realworld.application.member.provided;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintViolationException;
import jongwon.realworld.domain.member.*;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.Test;

class MemberRegisterTest extends IntegrationTest {

  @Test
  void register() {
    Member member = memberRegister.register(createMemberRegisterRequest());

    assertThat(member.getId()).isNotNull();
  }

  @Test
  void duplicateEmailFail() {
    Member member = memberRegister.register(createMemberRegisterRequest());

    assertThatThrownBy(() -> memberRegister.register(createMemberRegisterRequest()))
        .isInstanceOf(DuplicateEmailException.class);
  }

  @Test
  void memberRegisterRequestFail() {
    // 잘못된 이메일 형식
    assertThatThrownBy(
            () ->
                memberRegister.register(
                    new MemberRegisterRequest("jongwon", "invalid Email", "secret")))
        .isInstanceOf(ConstraintViolationException.class);

    // 너무 짧은 닉네임 형식
    assertThatThrownBy(
            () ->
                memberRegister.register(
                    new MemberRegisterRequest("jong", "jongwon@realworld.app", "dooriAndJongwon")))
        .isInstanceOf(ConstraintViolationException.class);

    // 너무 짧은 비밀번호 형식
    assertThatThrownBy(
            () ->
                memberRegister.register(
                    new MemberRegisterRequest("jongwon", "jongwon@realworld.app", "d")))
        .isInstanceOf(ConstraintViolationException.class);
  }

  @Test
  void updateInfo() {
    Member member = memberRegister.register(createMemberRegisterRequest());
    entityManager.flush();
    entityManager.clear();

    member =
        memberRegister.updateInfo(
            member.getId(),
            new MemberInfoUpdateRequest(
                member.getEmail().getAddress(),
                member.getUsername(),
                "hwaypeong",
                "https://i.stack.imgur.com/xHWG8.jpg",
                "안녕하세요, 이종원이라고 합니다"));
    entityManager.flush();
    entityManager.clear();

    assertThat(member.getImage()).isEqualTo(new Image("https://i.stack.imgur.com/xHWG8.jpg"));
    assertThat(member.getBio()).isEqualTo("안녕하세요, 이종원이라고 합니다");
  }

  @Test
  void updateInfoFailDuplicateEmail() {
    Member member = memberRegister.register(createMemberRegisterRequest("jongwon@hwapyeong.com"));
    Member otherMember =
        memberRegister.register(createMemberRegisterRequest("doori@hwapyeong.com"));

    entityManager.flush();
    entityManager.clear();

    assertThatThrownBy(
            () ->
                memberRegister.updateInfo(
                    member.getId(),
                    new MemberInfoUpdateRequest(
                        otherMember.getEmail().getAddress(),
                        member.getUsername(),
                        "hwapyeong",
                        "https://i.stack.imgur.com/xHWG8.jpg",
                        "안녕하세요, 이종원이라고 합니다")))
        .isInstanceOf(DuplicateEmailException.class);
  }

  @Test
  void updateInfoFailInvalidRequestValue() {
    Member member = memberRegister.register(createMemberRegisterRequest("jongwon@hwapyeong.com"));

    assertThatThrownBy(
            () ->
                memberRegister.updateInfo(
                    member.getId(), new MemberInfoUpdateRequest(null, null, null, null, null)))
        .isInstanceOf(ConstraintViolationException.class);
  }
}
