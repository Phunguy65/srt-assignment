package com.srt.todo.application.usecase;

import com.srt.todo.domain.exception.TodoNotFoundException;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.TodoRepository;
import java.util.UUID;

/** Retrieves a single Todo, raising a not-found error when absent. */
public class GetTodoInteractor implements GetTodo {

  private final TodoRepository repository;

  public GetTodoInteractor(TodoRepository repository) {
    this.repository = repository;
  }

  @Override
  public Todo getByIdForOwner(UUID id, UUID ownerId) {
    return repository
        .findByIdAndOwnerId(id, ownerId)
        .orElseThrow(() -> new TodoNotFoundException(id));
  }
}
