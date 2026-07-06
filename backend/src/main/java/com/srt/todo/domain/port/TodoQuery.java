package com.srt.todo.domain.port;

import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.TodoStatus;
import java.util.UUID;

/**
 * Filter, search, paging, and sort criteria for listing a single owner's Todos. Null filter fields
 * mean "no filter applied".
 */
public record TodoQuery(
    UUID ownerId,
    TodoStatus status,
    Priority priority,
    String search,
    int page,
    int size,
    String sortField,
    SortDirection sortDirection) {

  public TodoQuery {
    if (page < 0) {
      page = 0;
    }
    if (size <= 0) {
      size = 10;
    }
    if (sortField == null || sortField.isBlank()) {
      sortField = "createdAt";
    }
    if (sortDirection == null) {
      sortDirection = SortDirection.DESC;
    }
  }
}
