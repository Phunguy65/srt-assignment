package com.srt.todo.infrastructure.web.dto;

import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.TodoStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Request payload for a full update of a Todo. */
public record UpdateTodoRequest(
    @NotBlank(message = "Title must not be blank")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,
    @Size(max = 2000, message = "Description must not exceed 2000 characters") String description,
    @NotNull(message = "Status must not be null") TodoStatus status,
    @NotNull(message = "Priority must not be null") Priority priority,
    LocalDate dueDate) {}
