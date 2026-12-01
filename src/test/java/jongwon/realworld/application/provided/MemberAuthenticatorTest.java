package jongwon.realworld.application.provided;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.RealWorldTestConfiguration;
import jongwon.realworld.domain.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static jongwon.realworld.domain.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@Import(RealWorldTestConfiguration.class)
class MemberAuthenticatorTest {

    @Autowired
    MemberAuthenticator memberAuthenticator;

    @Autowired
    MemberRegister memberRegister;

    @Test
    void login(){
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
        memberRegister.register(memberRegisterRequest);

        MemberLoginRequest memberLoginRequest = new MemberLoginRequest(memberRegisterRequest.email(), memberRegisterRequest.password());
        Member member = memberAuthenticator.login(memberLoginRequest);
    }
    
    @Test
    void loginFailedEmailNotExist(){
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
        memberRegister.register(memberRegisterRequest);

        assertThatThrownBy(() -> memberAuthenticator.login(new MemberLoginRequest("doori@realworld.app", "hwapeyong123")))
                .isInstanceOf(LoginFailedException.class);
    }

    @Test
    void loginFailedWrongPassword(){
        MemberRegisterRequest memberRegisterRequest = createMemberRegisterRequest();
        memberRegister.register(memberRegisterRequest);

        assertThatThrownBy(() -> memberAuthenticator.login(new MemberLoginRequest(memberRegisterRequest.email(), memberRegisterRequest.password() + "1234")))
                .isInstanceOf(LoginFailedException.class);
    }

}