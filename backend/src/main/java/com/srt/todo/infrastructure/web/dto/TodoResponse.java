package com.srt.todo.infrastructure.web.dto;

import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.TodoStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Response representation of a Todo returned by the API. */
public record TodoResponse(
    UUID id,
    String title,
    String description,
    TodoStatus status,
    Priority priority,
    LocalDate dueDate,
    Instant createdAt,
    Instant updatedAt) {}
