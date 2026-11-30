package jongwon.realworld.application.required;

import jongwon.realworld.domain.Member;
import org.springframework.data.repository.Repository;

public interface MemberRepository extends Repository<Member, Long> {
    Member save(Member member);
}
