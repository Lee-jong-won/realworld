package jongwon.realworld.domain.member;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTest {

    @Test
    void equality(){
        var email1 = new Email("jongwon@realworld.app");
        var email2 = new Email("jongwon@realworld.app");

        assertThat(email1).isEqualTo(email2);
    }

    @Test
    void invalidEmail(){
        assertThatThrownBy(() -> new Email("jongwon")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Email("jongwon@app")).isInstanceOf(IllegalArgumentException.class);
    }

}