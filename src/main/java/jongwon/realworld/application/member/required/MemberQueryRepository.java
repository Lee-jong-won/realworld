package jongwon.realworld.application.member.required;

import jongwon.realworld.application.member.required.query.MemberView;
import jongwon.realworld.domain.member.Member;

import java.util.Optional;

public interface MemberQueryRepository {

    Optional<MemberView> findByUsername(String username);


}
