package jongwon.realworld.application.provided;

import jongwon.realworld.domain.Member;


/**
 * 회원을 조회한다
 */
public interface MemberFinder {
    Member find(Long memberId);

    Member findByUsername(String username);
}
