package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.webapi.dto.MemberRegisterResponse;
import jongwon.realworld.application.provided.MemberRegister;
import jongwon.realworld.domain.Member;
import jongwon.realworld.domain.MemberRegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MemberApi {

    private final MemberRegister memberRegister;

    @PostMapping("/api/members")
    public MemberRegisterResponse register(@RequestBody MemberRegisterRequest memberRegisterRequest){
        Member member = memberRegister.register(memberRegisterRequest);
        return MemberRegisterResponse.of(member);
    }

}
