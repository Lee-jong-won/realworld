package jongwon.realworld.application.member;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.member.provided.MemberFinder;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.application.member.required.MemberRepository;
import jongwon.realworld.domain.member.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@RequiredArgsConstructor
@Validated
@Transactional
public class MemberModifyService implements MemberRegister {

  private final MemberRepository memberRepository;
  private final PasswordEncoder passwordEncoder;
  private final MemberFinder memberFinder;

  @Override
  public Member register(MemberRegisterRequest memberRegisterRequest) {
    checkDuplicateEmailForRegister(memberRegisterRequest.email());

    Member member = Member.register(memberRegisterRequest, passwordEncoder);

    memberRepository.save(member);

    return member;
  }

  @Override
  public Member updateInfo(Long memberId, MemberInfoUpdateRequest memberInfoUpdateRequest) {
    Member member = memberFinder.find(memberId);

    checkDuplicateEmailForUpdate(member.getEmail().getAddress(), memberInfoUpdateRequest.email());

    member.updateInfo(memberInfoUpdateRequest, passwordEncoder);

    return memberRepository.save(member);
  }

  private void checkDuplicateEmailForRegister(String email) {
    checkDuplicateEmail(email);
  }

  private void checkDuplicateEmailForUpdate(String email, String requestedEmail) {
    if (!email.equals(requestedEmail)) {
      checkDuplicateEmail(requestedEmail);
    }
  }

  private void checkDuplicateEmail(String email) {
    if (memberRepository.findByEmail(new Email(email)).isPresent())
      throw new DuplicateEmailException("이미 사용중인 이메일입니다: " + email);
  }
}
