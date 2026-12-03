package jongwon.realworld.application.provided.member;

import jakarta.validation.Valid;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberInfoUpdateRequest;
import jongwon.realworld.domain.member.MemberRegisterRequest;

public interface MemberRegister {
    Member register(@Valid MemberRegisterRequest memberRegisterRequest);
    Member updateInfo(Long memberId, @Valid MemberInfoUpdateRequest memberInfoUpdateRequest);
}
