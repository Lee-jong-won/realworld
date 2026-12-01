package jongwon.realworld.application.provided;

public class LoginFailedException extends RuntimeException {
    public LoginFailedException(String message){
        super(message);
    }
}
