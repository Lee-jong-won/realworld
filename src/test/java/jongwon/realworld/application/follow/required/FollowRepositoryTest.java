package jongwon.realworld.application.follow.required;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.application.member.required.MemberRepository;
import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class FollowRepositoryTest {

    @Autowired
    FollowRepository followRepository;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    void findByFollowerAndFollowee(){
        Member member1 = memberRepository.save(MemberFixture.createMember("jongwon@hwapyeong.com"));
        Member member2 = memberRepository.save(MemberFixture.createMember("doori@hwapyeong.com"));
        Follow follow = followRepository.save(new Follow(member1, member2));
        entityManager.flush();
        entityManager.clear();

        Follow found = followRepository.findByFollowerAndFollowee(member1, member2).orElseThrow();

        assertThat(found).isEqualTo(follow);
    }

    @Test
    void duplicateFollowFail(){
        Member member1 = memberRepository.save(MemberFixture.createMember("jongwon@hwapyeong.com"));
        Member member2 = memberRepository.save(MemberFixture.createMember("doori@hwapyeong.com"));

        followRepository.save(new Follow(member1, member2));
        entityManager.flush();
        entityManager.clear();

        assertThatThrownBy(() -> followRepository.save(new Follow(member1, member2))).isInstanceOf(DataIntegrityViolationException.class);
    }
}