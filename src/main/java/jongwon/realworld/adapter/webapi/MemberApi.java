package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.webapi.dto.MemberResponse;
import jongwon.realworld.application.provided.LoginResult;
import jongwon.realworld.application.provided.MemberAuthenticator;
import jongwon.realworld.application.provided.MemberRegister;
import jongwon.realworld.application.required.TokenProvider;
import jongwon.realworld.domain.Member;
import jongwon.realworld.domain.MemberLoginRequest;
import jongwon.realworld.domain.MemberRegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MemberApi {

    private final MemberRegister memberRegister;
    private final MemberAuthenticator memberAuthenticator;

    @PostMapping("/api/users")
    public MemberResponse register(@RequestBody MemberRegisterRequest memberRegisterRequest){
        Member member = memberRegister.register(memberRegisterRequest);
        return MemberResponse.of(member);
    }

    @GetMapping("/api/users/login")
    public MemberResponse login(@RequestBody MemberLoginRequest memberLoginRequest){
        LoginResult loginResult = memberAuthenticator.login(memberLoginRequest);
        return MemberResponse.of(loginResult.member(), loginResult.token());
    }

}
