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

  Optional<Todo> findById(UUID id);

  boolean existsById(UUID id);

  void deleteById(UUID id);

  PageResult<Todo> search(TodoQuery query);
}
