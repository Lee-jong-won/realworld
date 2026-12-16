package jongwon.realworld.adapter;

import jakarta.validation.ConstraintViolationException;
import jongwon.realworld.adapter.security.authenticate.ExpiredTokenException;
import jongwon.realworld.adapter.security.authenticate.WrongTokenFormatException;
import jongwon.realworld.application.member.provided.LoginFailedException;
import jongwon.realworld.domain.InvalidAuthorException;
import jongwon.realworld.domain.article.DuplicateSlugException;
import jongwon.realworld.domain.member.DuplicateEmailException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class ApiControllerAdvice {

  @ExceptionHandler(Exception.class)
  public ProblemDetail handleException(Exception exception) {
    return getProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, exception);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ProblemDetail handleConstraintViolationException(ConstraintViolationException exception) {
    return getProblemDetail(HttpStatus.BAD_REQUEST, exception);
  }

  @ExceptionHandler({DuplicateEmailException.class, DuplicateSlugException.class})
  public ProblemDetail emailExceptionHandler(RuntimeException exception) {
    return getProblemDetail(HttpStatus.CONFLICT, exception);
  }

  @ExceptionHandler(LoginFailedException.class)
  public ProblemDetail loginFailedExceptionHandler(LoginFailedException exception) {
    return getProblemDetail(HttpStatus.BAD_REQUEST, exception);
  }

  @ExceptionHandler(InvalidAuthorException.class)
  public ProblemDetail invalidAuthorExceptionHandler(InvalidAuthorException exception) {
    return getProblemDetail(HttpStatus.UNAUTHORIZED, exception);
  }

  @ExceptionHandler(ExpiredTokenException.class)
  public ProblemDetail expiredTokenExceptionHandler(ExpiredTokenException exception) {
    return getProblemDetail(HttpStatus.UNAUTHORIZED, exception);
  }

  @ExceptionHandler(WrongTokenFormatException.class)
  public ProblemDetail wrongTokenFormatExceptionHandler(WrongTokenFormatException exception) {
    return getProblemDetail(HttpStatus.UNAUTHORIZED, exception);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ProblemDetail illegalArgumentExceptionHandler(IllegalArgumentException exception) {
    return getProblemDetail(HttpStatus.BAD_REQUEST, exception);
  }

  private static ProblemDetail getProblemDetail(HttpStatus status, Exception exception) {
    ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, exception.getMessage());

    problemDetail.setProperty("timestamp", LocalDateTime.now());
    problemDetail.setProperty("exception", exception.getClass().getSimpleName());

    return problemDetail;
  }
}
