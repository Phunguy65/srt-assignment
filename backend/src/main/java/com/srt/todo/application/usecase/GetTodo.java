package com.srt.todo.application.usecase;

import com.srt.todo.domain.model.Todo;
import java.util.UUID;

public interface GetTodo {

  Todo getById(UUID id);
}
