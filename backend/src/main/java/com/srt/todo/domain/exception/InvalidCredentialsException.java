package com.srt.todo.domain.exception;

/** Raised when authentication fails due to an unknown identifier or wrong password. */
public class InvalidCredentialsException extends RuntimeException {

  public InvalidCredentialsException() {
    super("Invalid credentials");
  }
}
