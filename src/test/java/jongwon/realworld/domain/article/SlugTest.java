package jongwon.realworld.domain.article;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SlugTest {

  @Test
  void transform() {
    assertThat(Slug.from("how to train your dragon"))
        .isEqualTo(new Slug("how-to-train-your-dragon"));
    assertThat(Slug.from("how to train your dragon 2"))
        .isEqualTo(new Slug("how-to-train-your-dragon-2"));
  }
}
