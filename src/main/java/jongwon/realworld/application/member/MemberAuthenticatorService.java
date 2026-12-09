package jongwon.realworld.application.member;

import jongwon.realworld.application.member.provided.LoginFailedException;
import jongwon.realworld.application.member.provided.LoginResult;
import jongwon.realworld.application.member.provided.MemberAuthenticator;
import jongwon.realworld.application.member.required.MemberRepository;
import jongwon.realworld.application.member.required.TokenProvider;
import jongwon.realworld.domain.member.Email;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberLoginRequest;
import jongwon.realworld.domain.member.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberAuthenticatorService implements MemberAuthenticator {

    private final MemberRepository memberRepository;
    private final TokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResult login(MemberLoginRequest loginRequest) throws LoginFailedException {
        Member member =
                memberRepository
                        .findByEmail(new Email(loginRequest.email()))
                        .orElseThrow(() -> new LoginFailedException("이메일이 존재하지 않습니다."));

        if (!member.verifyPassword(loginRequest.password(), passwordEncoder))
            throw new LoginFailedException("잘못된 비밀번호 입니다.");

        String token = tokenProvider.createToken(member.getEmail().getAddress());

        return new LoginResult(member, token);
    }
}
