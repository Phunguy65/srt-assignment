package com.srt.todo.application.command;

import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.TodoStatus;
import java.time.LocalDate;
import java.util.UUID;

/** Input for a full update of a Todo's mutable fields, scoped to the owning user. */
public record UpdateTodoCommand(
    UUID ownerId,
    String title,
    String description,
    TodoStatus status,
    Priority priority,
    LocalDate dueDate) {}
