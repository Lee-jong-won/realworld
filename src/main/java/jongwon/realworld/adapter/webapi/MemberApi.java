package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.security.LoginMember;
import jongwon.realworld.adapter.webapi.dto.MemberResponse;
import jongwon.realworld.application.provided.LoginResult;
import jongwon.realworld.application.provided.MemberAuthenticator;
import jongwon.realworld.application.provided.MemberRegister;
import jongwon.realworld.application.required.TokenProvider;
import jongwon.realworld.domain.Member;
import jongwon.realworld.domain.MemberInfoUpdateRequest;
import jongwon.realworld.domain.MemberLoginRequest;
import jongwon.realworld.domain.MemberRegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class MemberApi {

    private final MemberRegister memberRegister;
    private final MemberAuthenticator memberAuthenticator;

    @PostMapping("/api/users")
    public MemberResponse register(@RequestBody MemberRegisterRequest memberRegisterRequest){
        return MemberResponse.of(memberRegister.register(memberRegisterRequest));
    }

    @GetMapping("/api/users/login")
    public MemberResponse login(@RequestBody MemberLoginRequest memberLoginRequest){
        LoginResult loginResult = memberAuthenticator.login(memberLoginRequest);
        return MemberResponse.of(loginResult.member(), loginResult.token());
    }

    @GetMapping("/api/user")
    public MemberResponse currentUser(@LoginMember Member member, @RequestHeader("Authorization") String authorization){
        return MemberResponse.of(member, authorization);
    }

    @PutMapping("/api/user")
    public MemberResponse updateUser(@LoginMember Member member,
                                     @RequestBody MemberInfoUpdateRequest memberInfoUpdateRequest,
                                     @RequestHeader("Authorization") String authorization){
        return MemberResponse.of(memberRegister.updateInfo(member.getId(), memberInfoUpdateRequest), authorization);
    }
}
