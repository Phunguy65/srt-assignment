package com.srt.todo.application.command;

import com.srt.todo.domain.model.Priority;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Input for creating a Todo owned by the given user. Framework-agnostic; validation of presence and
 * length is enforced by the domain entity.
 */
public record CreateTodoCommand(
    UUID ownerId, String title, String description, Priority priority, LocalDate dueDate) {}
