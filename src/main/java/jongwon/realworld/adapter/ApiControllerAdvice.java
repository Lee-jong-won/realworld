package jongwon.realworld.adapter;

import jongwon.realworld.application.provided.LoginFailedException;
import jongwon.realworld.domain.DuplicateEmailException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class ApiControllerAdvice {

    @ExceptionHandler(DuplicateEmailException.class)
    public ProblemDetail emailExceptionHandler(DuplicateEmailException exception){
        return getProblemDetail(HttpStatus.CONFLICT, exception);
    }

    @ExceptionHandler(LoginFailedException.class)
    public ProblemDetail loginFailedExceptionHandler(LoginFailedException exception){
        return getProblemDetail(HttpStatus.BAD_REQUEST,exception);
    }

    private static ProblemDetail getProblemDetail(HttpStatus status, Exception exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, exception.getMessage());

        problemDetail.setProperty("timestamp", LocalDateTime.now());
        problemDetail.setProperty("exception", exception.getClass().getSimpleName());

        return problemDetail;
    }
}
