package com.srt.todo.domain.exception;

import java.util.UUID;

/** Raised when a Todo referenced by id does not exist. */
public class TodoNotFoundException extends RuntimeException {

  public TodoNotFoundException(UUID id) {
    super("Todo not found: " + id);
  }
}
