package com.srt.todo.application.usecase;

import com.srt.todo.domain.exception.TodoNotFoundException;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.TodoRepository;
import java.time.Clock;
import java.util.UUID;

/** Toggles a Todo's status between TODO and DONE and refreshes its updatedAt timestamp. */
public class ToggleTodoStatusInteractor implements ToggleTodoStatus {

  private final TodoRepository repository;
  private final Clock clock;

  public ToggleTodoStatusInteractor(TodoRepository repository, Clock clock) {
    this.repository = repository;
    this.clock = clock;
  }

  @Override
  public Todo toggle(UUID id, UUID ownerId) {
    Todo todo =
        repository.findByIdAndOwnerId(id, ownerId).orElseThrow(() -> new TodoNotFoundException(id));
    todo.toggleStatus(clock.instant());
    return repository.save(todo);
  }
}
