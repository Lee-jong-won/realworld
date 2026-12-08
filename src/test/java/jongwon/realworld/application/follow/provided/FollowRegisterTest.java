package jongwon.realworld.application.follow.provided;


import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.application.follow.required.FollowRepository;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.MemberRegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class FollowRegisterTest {

    @Autowired
    MemberRegister memberRegister;

    @Autowired
    FollowRegister followRegister;

    @Autowired
    FollowRepository followRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    void follow(){
        MemberRegisterRequest memberRegisterRequest1 = createMemberRegisterRequest("jongwon","jongwon@hwapyeong.com");
        memberRegister.register(memberRegisterRequest1);

        MemberRegisterRequest memberRegisterRequest2 = createMemberRegisterRequest("doori", "doori@hwapyeong.com");
        memberRegister.register(memberRegisterRequest2);

        Follow follow = followRegister.follow(memberRegisterRequest1.username(), memberRegisterRequest2.username());

        assertThat(follow.getId()).isNotNull();
    }

    @Test
    void unfollow(){
        MemberRegisterRequest memberRegisterRequest1 = createMemberRegisterRequest("jongwon", "jongwon@hwapyeong.com");
        memberRegister.register(memberRegisterRequest1);

        MemberRegisterRequest memberRegisterRequest2 = createMemberRegisterRequest("doori", "doori@hwapyeong.com");
        memberRegister.register(memberRegisterRequest2);

        Follow follow = followRegister.follow(memberRegisterRequest1.username(), memberRegisterRequest2.username());
        entityManager.flush();;
        entityManager.clear();

        followRegister.unFollow(memberRegisterRequest1.username(), memberRegisterRequest2.username());
        entityManager.flush();
        entityManager.clear();

        Optional<Follow> found = followRepository.findById(follow.getId());

        assertThat(found).isEmpty();
    }

}