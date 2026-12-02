package jongwon.realworld.application.required;

public interface TokenProvider {

    String createToken(String email);
    String verifyToken(String token);

}
