package jongwon.realworld.application.member.required;

public interface TokenProvider {

    String createToken(String email);
    String verifyToken(String token);

}
