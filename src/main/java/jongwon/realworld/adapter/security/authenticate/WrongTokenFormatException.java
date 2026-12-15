package jongwon.realworld.adapter.security.authenticate;

public class WrongTokenFormatException extends RuntimeException {
  public WrongTokenFormatException(String message) {
    super("잘못된 토큰 형식입니다");
  }
}
