package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.security.LoginMember;
import jongwon.realworld.adapter.webapi.dto.MemberResponse;
import jongwon.realworld.application.member.provided.LoginResult;
import jongwon.realworld.application.member.provided.MemberAuthenticator;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberInfoUpdateRequest;
import jongwon.realworld.domain.member.MemberLoginRequest;
import jongwon.realworld.domain.member.MemberRegisterRequest;
import lombok.RequiredArgsConstructor;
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
