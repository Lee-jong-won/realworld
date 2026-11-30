package jongwon.realworld.domain;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static jongwon.realworld.domain.MemberFixture.createMemberRegisterRequest;
import static jongwon.realworld.domain.MemberFixture.createPasswordEncoder;
import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

class MemberTest {

    Member member;
    PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp(){
        this.passwordEncoder = createPasswordEncoder();
        member = Member.register(createMemberRegisterRequest(), passwordEncoder);
    }

    @Test
    void createMember(){
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    @Test
    void activate(){
        member.activate();

        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
    }

    @Test
    void activeFail(){
        member.activate();
        assertThatThrownBy(() -> member.activate()).isInstanceOf(IllegalStateException.class);
    }
    
    @Test
    void verifyPassword(){
        assertThat(member.verifyPassword("hwapyeong", passwordEncoder)).isTrue();
    }
    
    @Test
    void changeUserName(){
        assertThat(member.getUsername()).isEqualTo("jongwon");

        member.changeUsername("Doori");

        assertThat(member.getUsername()).isEqualTo("Doori");
    }
    
    @Test
    void changeEmail(){
        assertThat(member.getEmail()).isEqualTo(new Email("jongwon@realworld.app"));

        member.changeEmail("doori@realworld.app");

        assertThat(member.getEmail()).isEqualTo(new Email("doori@realworld.app"));
    }
    
    @Test
    void changePassword(){
        assertThat(member.verifyPassword("secret", passwordEncoder));
        
        member.changePassword("verySecret", passwordEncoder);
        
        assertThat(member.verifyPassword("verySecret", passwordEncoder)).isTrue();
    }
    
    @Test
    void changeImage(){
        assertThat(member.getImage()).isNull();

        member.changeImage("image1");
        
        assertThat(member.getImage()).isEqualTo("image1");
    }

    @Test
    void changeBio(){
        assertThat(member.getBio()).isNull();

        member.changeBio("화평교회 2청년부 이종원입니다!");

        assertThat(member.getBio()).isEqualTo("화평교회 2청년부 이종원입니다!");
    }

    @Test
    void isActive(){
        assertThat(member.isActive()).isFalse();

        member.activate();

        assertThat(member.isActive()).isTrue();
    }
    
    @Test
    void invalidEmail(){
        assertThatThrownBy(() -> Member.register(createMemberRegisterRequest("invalid email"), passwordEncoder)).
                isInstanceOf(IllegalArgumentException.class);

        Member.register(createMemberRegisterRequest(), passwordEncoder);
    }
}