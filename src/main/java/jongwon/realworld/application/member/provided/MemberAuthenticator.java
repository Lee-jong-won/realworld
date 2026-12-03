package jongwon.realworld.application.member.provided;

import jakarta.validation.Valid;
import jongwon.realworld.domain.member.MemberLoginRequest;

/**
 * 회원 인증
 */
public interface MemberAuthenticator {
    LoginResult login(@Valid MemberLoginRequest loginRequest) throws LoginFailedException;
}
