package jongwon.realworld.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    @Test
    void createMember(){
        var member = new Member("jongwon@realworld.app", "jongwon", "secret");

        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    @Test
    void constructNullCheck(){
        assertThatThrownBy(() -> new Member(null, "Toby", "secret")).
                isInstanceOf(NullPointerException.class);
    }
    
    @Test
    void activate(){
        var member = new Member("jongwon@realworld.app", "jongwon", "secret");

        member.activate();

        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
    }

    @Test
    void activeFail(){
        var member = new Member("jongwon@realworld.app", "jongwon", "secret");

        member.activate();
        assertThatThrownBy(() -> member.activate()).isInstanceOf(IllegalStateException.class);
    }
}