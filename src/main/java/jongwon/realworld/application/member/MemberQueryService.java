package jongwon.realworld.application.member;

import jongwon.realworld.application.member.provided.MemberFinder;
import jongwon.realworld.application.member.required.MemberQueryRepository;
import jongwon.realworld.application.member.required.MemberRepository;
import jongwon.realworld.application.member.required.query.MemberView;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberQueryService implements MemberFinder {

  private final MemberRepository memberRepository;
  private final MemberQueryRepository memberQueryRepository;

  @Override
  public Member find(Long memberId) {
    return memberRepository
        .findById(memberId)
        .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다. id : " + memberId));
  }

  @Override
  public Member findByUsername(String username) {
    return memberRepository
        .findByUsername(username)
        .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다. username : " + username));
  }

  @Override
  public MemberView findMemberViewByUsername(String username, Long viewerId) {
    return memberQueryRepository.findMemberViewByUsername(username, viewerId).orElseThrow(
            () -> new IllegalArgumentException("회원을 찾을 수 없습니다. username : " + username)
    );
  }
}
