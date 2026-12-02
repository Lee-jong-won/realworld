package jongwon.realworld.application.provided;

import jakarta.validation.Valid;
import jongwon.realworld.domain.Member;
import jongwon.realworld.domain.MemberLoginRequest;

/**
 * 회원 인증
 */
public interface MemberAuthenticator {
    LoginResult login(@Valid MemberLoginRequest loginRequest) throws LoginFailedException;
}
