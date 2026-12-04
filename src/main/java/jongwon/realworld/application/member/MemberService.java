package jongwon.realworld.application.member;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.member.provided.*;
import jongwon.realworld.application.member.required.MemberRepository;
import jongwon.realworld.application.member.required.TokenProvider;
import jongwon.realworld.domain.member.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@RequiredArgsConstructor
@Validated
@Transactional
public class MemberService implements MemberRegister, MemberFinder, MemberAuthenticator {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;

    @Override
    public Member register(MemberRegisterRequest memberRegisterRequest) {
        checkDuplicateEmail(memberRegisterRequest.email());

        Member member = Member.register(memberRegisterRequest, passwordEncoder);

        memberRepository.save(member);

        return member;
    }

    @Override
    public Member updateInfo(Long memberId, MemberInfoUpdateRequest memberInfoUpdateRequest) {
        Member member = find(memberId);

        if(memberInfoUpdateRequest.email() != null)
            checkDuplicateEmail(memberInfoUpdateRequest.email());

        member.updateInfo(memberInfoUpdateRequest, passwordEncoder);

        return memberRepository.save(member);
    }

    private void checkDuplicateEmail(String email) {
        if(memberRepository.findByEmail(new Email(email)).isPresent())
            throw new DuplicateEmailException("이미 사용중인 이메일입니다: " + email);
    }

    @Override
    public Member find(Long memberId) {
        return memberRepository.findById(memberId).orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다. id : " + memberId));
    }

    @Override
    public Member findByUsername(String username) {
        return memberRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다. username : " + username));
    }

    @Override
    public LoginResult login(MemberLoginRequest loginRequest) throws LoginFailedException {
        Member member = memberRepository.findByEmail(new Email(loginRequest.email()))
                .orElseThrow(
                        () -> new LoginFailedException("이메일이 존재하지 않습니다.")
                );

        if(!member.verifyPassword(loginRequest.password(), passwordEncoder))
            throw new LoginFailedException("잘못된 비밀번호 입니다.");

        String token = tokenProvider.createToken(member.getEmail().getAddress());

        return new LoginResult(member, token);
    }
}
