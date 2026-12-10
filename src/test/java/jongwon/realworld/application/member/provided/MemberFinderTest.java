package jongwon.realworld.application.member.provided;

import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberFixture;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MemberFinderTest extends IntegrationTest {

  @Test
  void find() {
    Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

    Member found = memberFinder.find(member.getId());

    assertThat(member.getId()).isEqualTo(found.getId());
  }
}
