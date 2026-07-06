package com.srt.todo.infrastructure.web.dto;

import com.srt.todo.domain.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Request payload for creating a Todo. */
public record CreateTodoRequest(
    @NotBlank(message = "Title must not be blank")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,
    @Size(max = 2000, message = "Description must not exceed 2000 characters") String description,
    Priority priority,
    LocalDate dueDate) {}
