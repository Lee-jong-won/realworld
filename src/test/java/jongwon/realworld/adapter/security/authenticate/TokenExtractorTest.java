package jongwon.realworld.adapter.security.authenticate;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TokenExtractorTest {

  @Test
  void extractToken() {
    assertThat(TokenExtractor.extractToken("Token jongwon")).isEqualTo("jongwon");
    assertThat(TokenExtractor.extractToken("Token ")).isEqualTo("");
    assertThat(TokenExtractor.extractToken("Toke")).isNull();
    assertThat(TokenExtractor.extractToken("Tokenizer")).isNull();
  }
}
