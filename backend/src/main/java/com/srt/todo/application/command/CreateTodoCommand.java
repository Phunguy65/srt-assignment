package com.srt.todo.application.command;

import com.srt.todo.domain.model.Priority;
import java.time.LocalDate;

/**
 * Input for creating a Todo. Framework-agnostic; validation of presence and length is enforced by
 * the domain entity.
 */
public record CreateTodoCommand(
    String title, String description, Priority priority, LocalDate dueDate) {}
