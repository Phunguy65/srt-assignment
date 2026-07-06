package com.srt.todo.infrastructure.web;

import com.srt.todo.domain.exception.DuplicateUserException;
import com.srt.todo.domain.exception.InvalidCredentialsException;
import com.srt.todo.domain.exception.InvalidTodoException;
import com.srt.todo.domain.exception.InvalidUserException;
import com.srt.todo.domain.exception.TodoNotFoundException;
import com.srt.todo.domain.exception.UserNotFoundException;
import com.srt.todo.infrastructure.security.InvalidTokenException;
import com.srt.todo.infrastructure.web.dto.ErrorResponse;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Translates exceptions into a consistent JSON error envelope without leaking stack traces. */
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    List<ErrorResponse.FieldError> fieldErrors =
        ex.getBindingResult().getFieldErrors().stream()
            .map(error -> new ErrorResponse.FieldError(error.getField(), error.getDefaultMessage()))
            .toList();
    return build(HttpStatus.BAD_REQUEST, "Validation failed for the request", fieldErrors);
  }

  @ExceptionHandler(InvalidTodoException.class)
  public ResponseEntity<ErrorResponse> handleInvalidTodo(InvalidTodoException ex) {
    return build(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
  }

  @ExceptionHandler(InvalidUserException.class)
  public ResponseEntity<ErrorResponse> handleInvalidUser(InvalidUserException ex) {
    return build(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
  }

  @ExceptionHandler(DuplicateUserException.class)
  public ResponseEntity<ErrorResponse> handleDuplicateUser(DuplicateUserException ex) {
    return build(HttpStatus.CONFLICT, ex.getMessage(), List.of());
  }

  @ExceptionHandler(InvalidCredentialsException.class)
  public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex) {
    return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), List.of());
  }

  @ExceptionHandler(InvalidTokenException.class)
  public ResponseEntity<ErrorResponse> handleInvalidToken(InvalidTokenException ex) {
    return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), List.of());
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception ex) {
    return build(
        HttpStatus.BAD_REQUEST,
        "Request could not be read or contains an invalid value",
        List.of());
  }

  @ExceptionHandler(TodoNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(TodoNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
  }

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", List.of());
  }

  private static ResponseEntity<ErrorResponse> build(
      HttpStatus status, String message, List<ErrorResponse.FieldError> fieldErrors) {
    ErrorResponse body =
        new ErrorResponse(
            Instant.now(), status.value(), status.getReasonPhrase(), message, fieldErrors);
    return ResponseEntity.status(status).body(body);
  }
}
