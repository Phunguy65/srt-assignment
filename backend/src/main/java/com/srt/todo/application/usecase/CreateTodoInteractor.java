package com.srt.todo.application.usecase;

import com.srt.todo.application.command.CreateTodoCommand;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.TodoRepository;
import java.time.Clock;

/** Creates a Todo with default status and consistent creation timestamps. */
public class CreateTodoInteractor implements CreateTodo {

  private final TodoRepository repository;
  private final Clock clock;

  public CreateTodoInteractor(TodoRepository repository, Clock clock) {
    this.repository = repository;
    this.clock = clock;
  }

  @Override
  public Todo create(CreateTodoCommand command) {
    Todo todo =
        Todo.create(
            command.ownerId(),
            command.title(),
            command.description(),
            command.priority(),
            command.dueDate(),
            clock.instant());
    return repository.save(todo);
  }
}
