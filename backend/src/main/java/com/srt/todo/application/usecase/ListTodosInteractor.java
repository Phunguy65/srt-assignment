package com.srt.todo.application.usecase;

import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.PageResult;
import com.srt.todo.domain.port.TodoQuery;
import com.srt.todo.domain.port.TodoRepository;

/** Lists Todos delegating filter, search, paging, and sort to the repository port. */
public class ListTodosInteractor implements ListTodos {

  private final TodoRepository repository;

  public ListTodosInteractor(TodoRepository repository) {
    this.repository = repository;
  }

  @Override
  public PageResult<Todo> list(TodoQuery query) {
    return repository.search(query);
  }
}
