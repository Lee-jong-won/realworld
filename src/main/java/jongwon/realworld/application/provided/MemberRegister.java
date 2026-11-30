package jongwon.realworld.application.provided;

import jongwon.realworld.domain.Member;
import jongwon.realworld.domain.MemberRegisterRequest;

public interface MemberRegister {
    Member register(MemberRegisterRequest memberRegisterRequest);
}
