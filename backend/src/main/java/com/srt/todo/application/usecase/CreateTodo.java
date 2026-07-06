package com.srt.todo.application.usecase;

import com.srt.todo.application.command.CreateTodoCommand;
import com.srt.todo.domain.model.Todo;

public interface CreateTodo {

  Todo create(CreateTodoCommand command);
}
