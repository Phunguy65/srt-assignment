package com.srt.todo.infrastructure.web;

import com.srt.todo.application.usecase.CreateTodo;
import com.srt.todo.application.usecase.DeleteTodo;
import com.srt.todo.application.usecase.GetTodo;
import com.srt.todo.application.usecase.ListTodos;
import com.srt.todo.application.usecase.ToggleTodoStatus;
import com.srt.todo.application.usecase.UpdateTodo;
import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.model.TodoStatus;
import com.srt.todo.domain.port.PageResult;
import com.srt.todo.domain.port.SortDirection;
import com.srt.todo.domain.port.TodoQuery;
import com.srt.todo.infrastructure.security.CurrentUserResolver;
import com.srt.todo.infrastructure.web.dto.CreateTodoRequest;
import com.srt.todo.infrastructure.web.dto.PageResponse;
import com.srt.todo.infrastructure.web.dto.TodoResponse;
import com.srt.todo.infrastructure.web.dto.UpdateTodoRequest;
import com.srt.todo.infrastructure.web.mapper.TodoWebMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for Todo management under /api/todos. */
@RestController
@RequestMapping("/api/todos")
public class TodoController {

  private final CreateTodo createTodo;
  private final GetTodo getTodo;
  private final ListTodos listTodos;
  private final UpdateTodo updateTodo;
  private final ToggleTodoStatus toggleTodoStatus;
  private final DeleteTodo deleteTodo;
  private final CurrentUserResolver currentUserResolver;

  public TodoController(
      CreateTodo createTodo,
      GetTodo getTodo,
      ListTodos listTodos,
      UpdateTodo updateTodo,
      ToggleTodoStatus toggleTodoStatus,
      DeleteTodo deleteTodo,
      CurrentUserResolver currentUserResolver) {
    this.createTodo = createTodo;
    this.getTodo = getTodo;
    this.listTodos = listTodos;
    this.updateTodo = updateTodo;
    this.toggleTodoStatus = toggleTodoStatus;
    this.deleteTodo = deleteTodo;
    this.currentUserResolver = currentUserResolver;
  }

  @GetMapping
  public PageResponse<TodoResponse> list(
      @RequestParam(required = false) TodoStatus status,
      @RequestParam(required = false) Priority priority,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "createdAt,desc") String sort) {
    UUID ownerId = currentUserResolver.requireCurrentUserId();
    TodoQuery query = buildQuery(ownerId, status, priority, search, page, size, sort);
    PageResult<Todo> result = listTodos.list(query);
    return TodoWebMapper.toResponse(result);
  }

  @GetMapping("/{id}")
  public TodoResponse getById(@PathVariable UUID id) {
    UUID ownerId = currentUserResolver.requireCurrentUserId();
    return TodoWebMapper.toResponse(getTodo.getByIdForOwner(id, ownerId));
  }

  @PostMapping
  public ResponseEntity<TodoResponse> create(@Valid @RequestBody CreateTodoRequest request) {
    UUID ownerId = currentUserResolver.requireCurrentUserId();
    Todo created = createTodo.create(TodoWebMapper.toCommand(ownerId, request));
    return ResponseEntity.created(URI.create("/api/todos/" + created.getId()))
        .body(TodoWebMapper.toResponse(created));
  }

  @PutMapping("/{id}")
  public TodoResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateTodoRequest request) {
    UUID ownerId = currentUserResolver.requireCurrentUserId();
    Todo updated = updateTodo.update(id, TodoWebMapper.toCommand(ownerId, request));
    return TodoWebMapper.toResponse(updated);
  }

  @PatchMapping("/{id}/status")
  public TodoResponse toggleStatus(@PathVariable UUID id) {
    UUID ownerId = currentUserResolver.requireCurrentUserId();
    return TodoWebMapper.toResponse(toggleTodoStatus.toggle(id, ownerId));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    UUID ownerId = currentUserResolver.requireCurrentUserId();
    deleteTodo.delete(id, ownerId);
    return ResponseEntity.noContent().build();
  }

  private static TodoQuery buildQuery(
      UUID ownerId,
      TodoStatus status,
      Priority priority,
      String search,
      int page,
      int size,
      String sort) {
    String sortField = "createdAt";
    SortDirection sortDirection = SortDirection.DESC;
    if (sort != null && !sort.isBlank()) {
      String[] parts = sort.split(",");
      sortField = parts[0].strip();
      if (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].strip())) {
        sortDirection = SortDirection.ASC;
      }
    }
    return new TodoQuery(ownerId, status, priority, search, page, size, sortField, sortDirection);
  }
}
