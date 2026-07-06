package com.srt.todo.infrastructure.web.mapper;

import com.srt.todo.application.command.CreateTodoCommand;
import com.srt.todo.application.command.UpdateTodoCommand;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.PageResult;
import com.srt.todo.infrastructure.web.dto.CreateTodoRequest;
import com.srt.todo.infrastructure.web.dto.PageResponse;
import com.srt.todo.infrastructure.web.dto.TodoResponse;
import com.srt.todo.infrastructure.web.dto.UpdateTodoRequest;
import java.util.UUID;

/** Manual mappers converting between web DTOs, application commands, and domain types. */
public final class TodoWebMapper {

  private TodoWebMapper() {}

  public static CreateTodoCommand toCommand(UUID ownerId, CreateTodoRequest request) {
    return new CreateTodoCommand(
        ownerId, request.title(), request.description(), request.priority(), request.dueDate());
  }

  public static UpdateTodoCommand toCommand(UUID ownerId, UpdateTodoRequest request) {
    return new UpdateTodoCommand(
        ownerId,
        request.title(),
        request.description(),
        request.status(),
        request.priority(),
        request.dueDate());
  }

  public static TodoResponse toResponse(Todo todo) {
    return new TodoResponse(
        todo.getId(),
        todo.getTitle(),
        todo.getDescription(),
        todo.getStatus(),
        todo.getPriority(),
        todo.getDueDate(),
        todo.getCreatedAt(),
        todo.getUpdatedAt());
  }

  public static PageResponse<TodoResponse> toResponse(PageResult<Todo> pageResult) {
    return new PageResponse<>(
        pageResult.content().stream().map(TodoWebMapper::toResponse).toList(),
        pageResult.page(),
        pageResult.size(),
        pageResult.totalElements(),
        pageResult.totalPages());
  }
}
