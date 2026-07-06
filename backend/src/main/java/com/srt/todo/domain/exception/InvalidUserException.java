package com.srt.todo.domain.exception;

/** Raised when a User violates a domain invariant such as email or name constraints. */
public class InvalidUserException extends RuntimeException {

  public InvalidUserException(String message) {
    super(message);
  }
}
