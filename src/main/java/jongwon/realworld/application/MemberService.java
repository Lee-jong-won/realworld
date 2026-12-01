package jongwon.realworld.application;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.provided.MemberFinder;
import jongwon.realworld.application.provided.MemberRegister;
import jongwon.realworld.application.required.MemberRepository;
import jongwon.realworld.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@RequiredArgsConstructor
@Validated
@Transactional
public class MemberService implements MemberRegister, MemberFinder {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Member register(MemberRegisterRequest memberRegisterRequest) {
        checkDuplicateEmail(memberRegisterRequest);

        Member member = Member.register(memberRegisterRequest, passwordEncoder);

        memberRepository.save(member);

        return member;
    }

    @Override
    public Member updateInfo(Long memberId, MemberInfoUpdateRequest memberInfoUpdateRequest) {
        Member member = find(memberId);

        member.updateInfo(memberInfoUpdateRequest, passwordEncoder);

        return memberRepository.save(member);
    }

    private void checkDuplicateEmail(MemberRegisterRequest memberRegisterRequest) {
        if(memberRepository.findByEmail(new Email(memberRegisterRequest.email())).isPresent())
            throw new DuplicateEmailException("이미 사용중인 이메일입니다: " + memberRegisterRequest.email());
    }

    @Override
    public Member find(Long memberId) {
        return memberRepository.findById(memberId).orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다. id : " + memberId));
    }
}
