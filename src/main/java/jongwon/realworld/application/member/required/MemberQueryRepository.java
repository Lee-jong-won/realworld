package jongwon.realworld.application.member.required;

import java.util.Optional;
import jongwon.realworld.application.member.required.query.MemberView;

public interface MemberQueryRepository {

  Optional<MemberView> findMemberViewByUsername(String username, Long viewerId);
}
