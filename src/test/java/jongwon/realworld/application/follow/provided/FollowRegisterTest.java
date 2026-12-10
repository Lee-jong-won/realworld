package jongwon.realworld.application.follow.provided;

import jongwon.realworld.application.follow.required.FollowRepository;
import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class FollowRegisterTest extends IntegrationTest {

  @Autowired
  FollowRepository followRepository;

  @BeforeEach
  void setUp(){
    prepareMemberRegister();
    prepareOtherMemberRegister();
  }

  @Test
  void follow() {
    Follow follow =
        followRegister.follow(member.getUsername(), otherMember.getUsername());

    assertThat(follow.getId()).isNotNull();
  }

  @Test
  void unfollow() {
    Follow follow =
        followRegister.follow(member.getUsername(), otherMember.getUsername());
    entityManager.flush();
    entityManager.clear();

    followRegister.unFollow(member.getUsername(), otherMember.getUsername());
    entityManager.flush();
    entityManager.clear();

    Optional<Follow> found = followRepository.findById(follow.getId());

    assertThat(found).isEmpty();
  }
}
