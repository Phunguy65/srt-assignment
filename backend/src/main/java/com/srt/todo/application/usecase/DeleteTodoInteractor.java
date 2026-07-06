package com.srt.todo.application.usecase;

import com.srt.todo.domain.exception.TodoNotFoundException;
import com.srt.todo.domain.port.TodoRepository;
import java.util.UUID;

/** Deletes a Todo, raising a not-found error when the id does not exist. */
public class DeleteTodoInteractor implements DeleteTodo {

  private final TodoRepository repository;

  public DeleteTodoInteractor(TodoRepository repository) {
    this.repository = repository;
  }

  @Override
  public void delete(UUID id, UUID ownerId) {
    if (!repository.existsByIdAndOwnerId(id, ownerId)) {
      throw new TodoNotFoundException(id);
    }
    repository.deleteById(id);
  }
}
