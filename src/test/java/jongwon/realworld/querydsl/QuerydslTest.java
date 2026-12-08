package jongwon.realworld.querydsl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberFixture;
import jongwon.realworld.domain.member.QMember;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class QuerydslTest {

    @Autowired
    EntityManager em;

    @Test
    void queryDsl(){
        Member member = MemberFixture.createMember();
        em.persist(member);

        JPAQueryFactory query = new JPAQueryFactory(em);
        QMember qMember = new QMember("m");

        Member result = query.selectFrom(qMember).fetchOne();

        assertThat(result).isEqualTo(member);
    }

}
