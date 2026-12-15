package jongwon.realworld.application.member.provided;

import jongwon.realworld.application.member.required.query.MemberView;
import jongwon.realworld.domain.member.Member;

/** 회원을 조회한다 */
public interface MemberFinder {
  Member find(Long memberId);

  Member findByUsername(String username);

  MemberView findMemberViewByUsername(String username, Long viewerId);
}
