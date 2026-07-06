package com.srt.todo.domain.exception;

import java.util.UUID;

/** Raised when a User referenced by id does not exist. */
public class UserNotFoundException extends RuntimeException {

  public UserNotFoundException(UUID id) {
    super("User not found: " + id);
  }
}
