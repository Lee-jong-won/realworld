package jongwon.realworld.domain.member;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageTest {

    @Test
    void equality(){
        var image1 = new Image("https://i.stack.imgur.com/xHWG8.jpg");
        var image2 = new Image("https://i.stack.imgur.com/xHWG8.jpg");

        assertThat(image1).isEqualTo(image2);
    }

    @Test
    void invalidImage(){
        assertThatThrownBy(() -> new Image("http://")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Image("http://hwapyeong")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Image("https://i.stack.imgur.com/xHWG8.exe")).isInstanceOf(IllegalArgumentException.class);
    }
}