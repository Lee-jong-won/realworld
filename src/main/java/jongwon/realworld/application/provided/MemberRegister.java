package jongwon.realworld.application.provided;

import jakarta.validation.Valid;
import jongwon.realworld.domain.Member;
import jongwon.realworld.domain.MemberInfoUpdateRequest;
import jongwon.realworld.domain.MemberRegisterRequest;

public interface MemberRegister {
    Member register(@Valid MemberRegisterRequest memberRegisterRequest);
    Member updateInfo(Long memberId, @Valid MemberInfoUpdateRequest memberInfoUpdateRequest);
}
