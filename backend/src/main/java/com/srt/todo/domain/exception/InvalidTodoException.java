package com.srt.todo.domain.exception;

/** Raised when a Todo violates a domain invariant such as title constraints. */
public class InvalidTodoException extends RuntimeException {

  public InvalidTodoException(String message) {
    super(message);
  }
}
