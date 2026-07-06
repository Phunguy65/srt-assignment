package com.srt.todo.application.usecase;

import com.srt.todo.application.command.UpdateTodoCommand;
import com.srt.todo.domain.exception.TodoNotFoundException;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.TodoRepository;
import java.time.Clock;
import java.util.UUID;

/** Applies a full update to an existing Todo and refreshes its updatedAt timestamp. */
public class UpdateTodoInteractor implements UpdateTodo {

  private final TodoRepository repository;
  private final Clock clock;

  public UpdateTodoInteractor(TodoRepository repository, Clock clock) {
    this.repository = repository;
    this.clock = clock;
  }

  @Override
  public Todo update(UUID id, UpdateTodoCommand command) {
    Todo todo =
        repository
            .findByIdAndOwnerId(id, command.ownerId())
            .orElseThrow(() -> new TodoNotFoundException(id));
    todo.update(
        command.title(),
        command.description(),
        command.status(),
        command.priority(),
        command.dueDate(),
        clock.instant());
    return repository.save(todo);
  }
}
