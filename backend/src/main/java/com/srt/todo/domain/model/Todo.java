package com.srt.todo.domain.model;

import com.srt.todo.domain.exception.InvalidTodoException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Core Todo domain entity. Framework-agnostic POJO that enforces its own invariants and exposes
 * explicit factory and update helpers to keep timestamps consistent.
 */
public final class Todo {

  private static final int TITLE_MAX_LENGTH = 200;
  private static final int DESCRIPTION_MAX_LENGTH = 2000;

  private final UUID id;
  private final UUID ownerId;
  private String title;
  private String description;
  private TodoStatus status;
  private Priority priority;
  private LocalDate dueDate;
  private final Instant createdAt;
  private Instant updatedAt;

  private Todo(
      UUID id,
      UUID ownerId,
      String title,
      String description,
      TodoStatus status,
      Priority priority,
      LocalDate dueDate,
      Instant createdAt,
      Instant updatedAt) {
    this.id = id;
    this.ownerId = ownerId;
    this.title = title;
    this.description = description;
    this.status = status;
    this.priority = priority;
    this.dueDate = dueDate;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  /** Rehydrates a Todo from persisted state without mutating timestamps. */
  public static Todo restore(
      UUID id,
      UUID ownerId,
      String title,
      String description,
      TodoStatus status,
      Priority priority,
      LocalDate dueDate,
      Instant createdAt,
      Instant updatedAt) {
    return new Todo(
        id, ownerId, title, description, status, priority, dueDate, createdAt, updatedAt);
  }

  /**
   * Creates a new Todo owned by the given user with a generated id, default status TODO, and
   * matching timestamps.
   */
  public static Todo create(
      UUID ownerId,
      String title,
      String description,
      Priority priority,
      LocalDate dueDate,
      Instant now) {
    String normalizedTitle = validateTitle(title);
    String normalizedDescription = validateDescription(description);
    Priority effectivePriority = priority == null ? Priority.MEDIUM : priority;
    return new Todo(
        UUID.randomUUID(),
        requireOwner(ownerId),
        normalizedTitle,
        normalizedDescription,
        TodoStatus.TODO,
        effectivePriority,
        dueDate,
        now,
        now);
  }

  /** Applies a full update to mutable fields and refreshes updatedAt. */
  public void update(
      String title,
      String description,
      TodoStatus status,
      Priority priority,
      LocalDate dueDate,
      Instant now) {
    this.title = validateTitle(title);
    this.description = validateDescription(description);
    this.status = status == null ? this.status : status;
    this.priority = priority == null ? this.priority : priority;
    this.dueDate = dueDate;
    this.updatedAt = now;
  }

  /** Flips status between TODO and DONE and refreshes updatedAt. */
  public void toggleStatus(Instant now) {
    this.status = this.status == TodoStatus.TODO ? TodoStatus.DONE : TodoStatus.TODO;
    this.updatedAt = now;
  }

  private static UUID requireOwner(UUID ownerId) {
    if (ownerId == null) {
      throw new InvalidTodoException("Owner must not be null");
    }
    return ownerId;
  }

  private static String validateTitle(String title) {
    if (title == null || title.isBlank()) {
      throw new InvalidTodoException("Title must not be blank");
    }
    String trimmed = title.strip();
    if (trimmed.length() > TITLE_MAX_LENGTH) {
      throw new InvalidTodoException("Title must not exceed " + TITLE_MAX_LENGTH + " characters");
    }
    return trimmed;
  }

  private static String validateDescription(String description) {
    if (description == null) {
      return null;
    }
    if (description.length() > DESCRIPTION_MAX_LENGTH) {
      throw new InvalidTodoException(
          "Description must not exceed " + DESCRIPTION_MAX_LENGTH + " characters");
    }
    return description;
  }

  public UUID getId() {
    return id;
  }

  public UUID getOwnerId() {
    return ownerId;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public TodoStatus getStatus() {
    return status;
  }

  public Priority getPriority() {
    return priority;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Todo todo)) {
      return false;
    }
    return Objects.equals(id, todo.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
