package jongwon.realworld.application.member.provided;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import jongwon.realworld.domain.member.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class MemberRegisterTest {

  @Autowired private MemberRegister memberRegister;

  @Autowired private EntityManager entityManager;

  @Test
  void register() {
    Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

    assertThat(member.getId()).isNotNull();
  }

  @Test
  void duplicateEmailFail() {
    Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

    assertThatThrownBy(() -> memberRegister.register(MemberFixture.createMemberRegisterRequest()))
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
    Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
    entityManager.flush();
    entityManager.clear();

    member =
        memberRegister.updateInfo(
            member.getId(),
            new MemberInfoUpdateRequest(
                null, null, null, "https://i.stack.imgur.com/xHWG8.jpg", "안녕하세요, 이종원이라고 합니다"));
    entityManager.flush();
    entityManager.clear();

    assertThat(member.getEmail()).isNotNull();
    assertThat(member.getUsername()).isNotNull();
    assertThat(member.getPasswordHash()).isNotNull();
    assertThat(member.getImage()).isEqualTo(new Image("https://i.stack.imgur.com/xHWG8.jpg"));
    assertThat(member.getBio()).isEqualTo("안녕하세요, 이종원이라고 합니다");
  }

  @Test
  void updateInfoFail() {
    Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
    entityManager.flush();
    entityManager.clear();

    assertThatThrownBy(
            () ->
                memberRegister.updateInfo(
                    member.getId(),
                    new MemberInfoUpdateRequest(
                        member.getEmail().getAddress(),
                        null,
                        null,
                        "https://i.stack.imgur.com/xHWG8.jpg",
                        "안녕하세요, 이종원이라고 합니다")))
        .isInstanceOf(DuplicateEmailException.class);
  }
}
