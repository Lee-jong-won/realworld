package jongwon.realworld.application.provided;


import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.application.required.FollowRepository;
import jongwon.realworld.domain.Follow;
import jongwon.realworld.domain.MemberRegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static jongwon.realworld.domain.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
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
        MemberRegisterRequest memberRegisterRequest1 = createMemberRegisterRequest("jongwon@hwapyeong.com");
        memberRegister.register(memberRegisterRequest1);

        MemberRegisterRequest memberRegisterRequest2 = createMemberRegisterRequest("doori@hwapyeong.com");
        memberRegister.register(memberRegisterRequest2);

        Follow follow = followRegister.follow(memberRegisterRequest1.email(), memberRegisterRequest2.email());

        assertThat(follow.getId()).isNotNull();
    }

    @Test
    void unfollow(){
        MemberRegisterRequest memberRegisterRequest1 = createMemberRegisterRequest("jongwon@hwapyeong.com");
        memberRegister.register(memberRegisterRequest1);

        MemberRegisterRequest memberRegisterRequest2 = createMemberRegisterRequest("doori@hwapyeong.com");
        memberRegister.register(memberRegisterRequest2);

        Follow follow = followRegister.follow(memberRegisterRequest1.email(), memberRegisterRequest2.email());
        entityManager.flush();;
        entityManager.clear();

        followRegister.unFollow(memberRegisterRequest1.email(), memberRegisterRequest2.email());
        entityManager.flush();
        entityManager.clear();

        Optional<Follow> found = followRepository.findById(follow.getId());

        assertThat(found).isEmpty();
    }

}