package jongwon.realworld.domain.member;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static jongwon.realworld.domain.member.MemberFixture.createPasswordEncoder;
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
        assertThat(member.getEmail()).isNotNull();
        assertThat(member.getPasswordHash()).isNotNull();
        assertThat(member.getUsername()).isNotNull();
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

        member.changeImage("https://i.stack.imgur.com/xHWG8.jpg");

        assertThat(member.getImage()).isEqualTo(new Image("https://i.stack.imgur.com/xHWG8.jpg"));
    }

    @Test
    void changeBio(){
        assertThat(member.getBio()).isNull();

        member.changeBio("화평교회 2청년부 이종원입니다!");

        assertThat(member.getBio()).isEqualTo("화평교회 2청년부 이종원입니다!");
    }

    @Test
    void updateInfo(){
        // 모든 값이 null 이면, 변경되지 않는다.
        member.updateInfo(new MemberInfoUpdateRequest(
                null, null, null, null, null), passwordEncoder);

        assertThat(member.getEmail()).isEqualTo(new Email("jongwon@realworld.app"));
        assertThat(member.getUsername()).isEqualTo("jongwon");
        assertThat(member.getPasswordHash()).isEqualTo(passwordEncoder.encode("hwapyeong"));

        // image와 bio만 지정하면, 그 값들만 바뀐다.
        member.updateInfo(new MemberInfoUpdateRequest(
                null, null, null, "https://i.stack.imgur.com/xHWG8.jpg", "안녕하세요, 이종원이라고 합니다"), passwordEncoder);

        assertThat(member.getEmail()).isEqualTo(new Email("jongwon@realworld.app"));
        assertThat(member.getUsername()).isEqualTo("jongwon");
        assertThat(member.getPasswordHash()).isEqualTo(passwordEncoder.encode("hwapyeong"));
        assertThat(member.getImage()).isEqualTo(new Image("https://i.stack.imgur.com/xHWG8.jpg"));
        assertThat(member.getBio()).isEqualTo("안녕하세요, 이종원이라고 합니다");
    }

}