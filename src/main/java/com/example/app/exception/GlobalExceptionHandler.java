package com.example.app.exception;

import com.example.app.generated.model.Error;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ItemNotFoundException.class)
  public ResponseEntity<Error> handleNotFound(ItemNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, "ITEM_NOT_FOUND", "アイテムが見つかりません");
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Error> handleValidation(MethodArgumentNotValidException ex) {
    var msg = ex.getBindingResult().getFieldErrors().stream()
        .findFirst()
        .map(f -> f.getField() + ": " + f.getDefaultMessage())
        .orElse("リクエストが不正です");
    return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", msg);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<Error> handleConstraint(ConstraintViolationException ex) {
    return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", ex.getMessage());
  }

  @ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
  public ResponseEntity<Error> handleAuth(AuthenticationException ex) {
    return build(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "認証に失敗しました");
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Error> handleOther(Exception ex) {
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "サーバー内部エラー");
  }

  private ResponseEntity<Error> build(HttpStatus status, String code, String message) {
    var err = new Error();
    err.setCode(code);
    err.setMessage(message);
    err.setTimestamp(OffsetDateTime.now());
    return ResponseEntity.status(status).body(err);
  }
}
