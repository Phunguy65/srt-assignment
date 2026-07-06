package com.srt.todo.application.usecase;

import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.PageResult;
import com.srt.todo.domain.port.TodoQuery;

public interface ListTodos {

  PageResult<Todo> list(TodoQuery query);
}
