package jongwon.realworld.application.provided;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.RealWorldTestConfiguration;
import jongwon.realworld.domain.Member;
import jongwon.realworld.domain.MemberFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Import(RealWorldTestConfiguration.class)
class MemberFinderTest {

    @Autowired
    MemberFinder memberFinder;

    @Autowired
    MemberRegister memberRegister;

    @Autowired
    EntityManager entityManager;

    @Test
    void find(){
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
        entityManager.clear();

        Member found = memberFinder.find(member.getId());

        assertThat(member.getId()).isEqualTo(found.getId());
    }
}