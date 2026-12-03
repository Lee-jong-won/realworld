package jongwon.realworld.domain.follow;

import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


class FollowTest {

    @Test
    void follow(){
        Member member1 = MemberFixture.createMember("jongwon@hwapyeong.com");
        Member member2 = MemberFixture.createMember("doori@hwapyeong.com");

        Follow follow = new Follow(member1, member2);

        assertThat(follow.getFollower()).isEqualTo(member1);
        assertThat(follow.getFollowee()).isEqualTo(member2);
    }
}