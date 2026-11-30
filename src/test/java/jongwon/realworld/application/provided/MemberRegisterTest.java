package jongwon.realworld.application.provided;

import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ValidationException;
import jongwon.realworld.RealWorldTestConfiguration;
import jongwon.realworld.domain.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Import(RealWorldTestConfiguration.class)
class MemberRegisterTest {

    @Autowired
    private MemberRegister memberRegister;

    @Test
    void register(){
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

        assertThat(member.getId()).isNotNull();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    @Test
    void duplicateEmailFail(){
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

        assertThatThrownBy(() -> memberRegister.register(MemberFixture.createMemberRegisterRequest()))
                .isInstanceOf(DuplicateEmailException.class);
    }
    
    @Test
    void memberRegisterRequestFail(){
        // 잘못된 이메일 형식
        assertThatThrownBy(() -> memberRegister.register(new MemberRegisterRequest("jongwon", "invalid Email", "secret"))).
                isInstanceOf(ConstraintViolationException.class);

        // 너무 짧은 닉네임 형식
        assertThatThrownBy(() -> memberRegister.register(new MemberRegisterRequest("jong", "jongwon@realworld.app", "dooriAndJongwon")))
                .isInstanceOf(ConstraintViolationException.class);

        // 너무 짧은 비밀번호 형식
        assertThatThrownBy(() -> memberRegister.register(new MemberRegisterRequest("jongwon", "jongwon@realworld.app", "d")))
                .isInstanceOf(ConstraintViolationException.class);
    }

}