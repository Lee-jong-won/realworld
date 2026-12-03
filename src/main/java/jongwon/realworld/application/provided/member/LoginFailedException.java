package jongwon.realworld.application.provided.member;

public class LoginFailedException extends RuntimeException {
    public LoginFailedException(String message){
        super(message);
    }
}
