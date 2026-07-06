package com.srt.todo.infrastructure.security;

/** Raised when a JWT is malformed, expired, or of an unexpected type. */
public class InvalidTokenException extends RuntimeException {

  public InvalidTokenException(String message) {
    super(message);
  }
}
