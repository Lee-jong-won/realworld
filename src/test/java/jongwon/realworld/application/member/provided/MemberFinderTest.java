package jongwon.realworld.application.member.provided;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

import jongwon.realworld.application.member.required.query.MemberView;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberFixture;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.Test;

class MemberFinderTest extends IntegrationTest {

  @Test
  void find() {
    Member member = memberRegister.register(createMemberRegisterRequest());

    Member found = memberFinder.find(member.getId());

    assertThat(member.getId()).isEqualTo(found.getId());
  }

  @Test
  void findMemberView(){
    Member member = memberRegister.register(createMemberRegisterRequest());

    MemberView memberView = memberFinder.findMemberViewByUsername(member.getUsername(), member.getId());

    assertThat(memberView.username()).isEqualTo(member.getUsername());
    assertThat(memberView.following()).isEqualTo(false);
  }
}
