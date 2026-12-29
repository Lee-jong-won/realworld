package jongwon.realworld.domain.member;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static jongwon.realworld.domain.member.MemberFixture.createPasswordEncoder;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MemberTest {

  Member member;
  PasswordEncoder passwordEncoder;

  @BeforeEach
  void setUp() {
    this.passwordEncoder = createPasswordEncoder();
    member = Member.register(createMemberRegisterRequest(), passwordEncoder);
  }

  @Test
  void createMember() {
    assertThat(member.getEmail()).isNotNull();
    assertThat(member.getPasswordHash()).isNotNull();
    assertThat(member.getUsername()).isNotNull();
  }

  @Test
  void verifyPassword() {
    assertThat(member.verifyPassword("hwapyeong", passwordEncoder)).isTrue();
  }

  @Test
  void updateInfo() {
    // 모든 값이 기존 멤버 정보와 동일하면, 변경되지 않는다.
    member.updateInfo(
        new MemberInfoUpdateRequest(
            member.getEmail().getAddress(), member.getUsername(), "hwapyeong", null, null),
        passwordEncoder);

    assertThat(member.getEmail()).isEqualTo(new Email("jongwon@realworld.app"));
    assertThat(member.getUsername()).isEqualTo("jongwon");
    assertThat(member.getPasswordHash()).isEqualTo(passwordEncoder.encode("hwapyeong"));

    // image와 bio만 다르면, 그 값들만 바뀐다.
    member.updateInfo(
        new MemberInfoUpdateRequest(
            member.getEmail().getAddress(),
            member.getUsername(),
            "hwapyeong",
            "https://i.stack.imgur.com/xHWG8.jpg",
            "안녕하세요, 이종원이라고 합니다"),
        passwordEncoder);

    assertThat(member.getEmail()).isEqualTo(new Email("jongwon@realworld.app"));
    assertThat(member.getUsername()).isEqualTo("jongwon");
    assertThat(member.getPasswordHash()).isEqualTo(passwordEncoder.encode("hwapyeong"));
    assertThat(member.getImage()).isEqualTo(new Image("https://i.stack.imgur.com/xHWG8.jpg"));
    assertThat(member.getBio()).isEqualTo("안녕하세요, 이종원이라고 합니다");
  }
}
