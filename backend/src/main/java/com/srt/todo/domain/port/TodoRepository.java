package com.srt.todo.domain.port;

import com.srt.todo.domain.model.Todo;
import java.util.Optional;
import java.util.UUID;

/**
 * Domain port for Todo persistence. Implemented by an infrastructure adapter. Depends only on
 * domain types; no framework leakage.
 */
public interface TodoRepository {

  Todo save(Todo todo);

  Optional<Todo> findByIdAndOwnerId(UUID id, UUID ownerId);

  boolean existsByIdAndOwnerId(UUID id, UUID ownerId);

  void deleteById(UUID id);

  PageResult<Todo> search(TodoQuery query);
}
