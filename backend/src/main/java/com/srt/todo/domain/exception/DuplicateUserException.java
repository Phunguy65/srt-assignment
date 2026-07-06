package com.srt.todo.domain.exception;

/** Raised when registration would violate the uniqueness of an email or username. */
public class DuplicateUserException extends RuntimeException {

  public DuplicateUserException(String message) {
    super(message);
  }
}
