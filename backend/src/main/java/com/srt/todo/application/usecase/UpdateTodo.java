package com.srt.todo.application.usecase;

import com.srt.todo.application.command.UpdateTodoCommand;
import com.srt.todo.domain.model.Todo;
import java.util.UUID;

public interface UpdateTodo {

  Todo update(UUID id, UpdateTodoCommand command);
}
