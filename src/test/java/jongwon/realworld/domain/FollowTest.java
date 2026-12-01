package jongwon.realworld.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;


class FollowTest {

    @Test
    void follow(){
        Member member1 = MemberFixture.createMember("jongwon@hwapyeong.com");
        Member member2 = MemberFixture.createMember("doori@hwapyeong.com");

        Follow follow = Follow.follow(member1, member2);

        assertThat(follow.getFollower()).isEqualTo(member1);
        assertThat(follow.getFollowee()).isEqualTo(member2);
    }
}