package com.srt.todo.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;

/** Consistent error envelope returned for all error responses. */
public record ErrorResponse(
    Instant timestamp, int status, String error, String message, List<FieldError> fieldErrors) {

  /** Field-level validation detail. */
  public record FieldError(String field, String message) {}
}
