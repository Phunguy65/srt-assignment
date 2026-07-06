package com.srt.todo.application.command;

import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.TodoStatus;
import java.time.LocalDate;

/** Input for a full update of a Todo's mutable fields. */
public record UpdateTodoCommand(
    String title, String description, TodoStatus status, Priority priority, LocalDate dueDate) {}
