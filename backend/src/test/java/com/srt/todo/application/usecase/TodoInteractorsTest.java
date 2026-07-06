package com.srt.todo.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.srt.todo.application.command.CreateTodoCommand;
import com.srt.todo.application.command.UpdateTodoCommand;
import com.srt.todo.domain.exception.InvalidTodoException;
import com.srt.todo.domain.exception.TodoNotFoundException;
import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.model.TodoStatus;
import com.srt.todo.domain.port.TodoRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TodoInteractorsTest {

  private static final Instant FIXED_NOW = Instant.parse("2026-01-01T00:00:00Z");
  private static final UUID OWNER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
  private static final UUID OTHER_OWNER_ID =
      UUID.fromString("00000000-0000-0000-0000-0000000000b2");

  @Mock private TodoRepository repository;

  private Clock clock;

  @BeforeEach
  void setUp() {
    clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
  }

  @Test
  void createPersistsTodoWithOwnerDefaultStatusAndTimestamps() {
    CreateTodoInteractor interactor = new CreateTodoInteractor(repository, clock);
    when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Todo result =
        interactor.create(
            new CreateTodoCommand(OWNER_ID, "Write report", "Quarterly", Priority.HIGH, null));

    ArgumentCaptor<Todo> captor = ArgumentCaptor.forClass(Todo.class);
    verify(repository).save(captor.capture());
    Todo saved = captor.getValue();
    assertThat(saved.getOwnerId()).isEqualTo(OWNER_ID);
    assertThat(saved.getStatus()).isEqualTo(TodoStatus.TODO);
    assertThat(saved.getPriority()).isEqualTo(Priority.HIGH);
    assertThat(saved.getCreatedAt()).isEqualTo(FIXED_NOW);
    assertThat(saved.getUpdatedAt()).isEqualTo(FIXED_NOW);
    assertThat(result.getTitle()).isEqualTo("Write report");
  }

  @Test
  void createDefaultsPriorityToMediumWhenAbsent() {
    CreateTodoInteractor interactor = new CreateTodoInteractor(repository, clock);
    when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Todo result = interactor.create(new CreateTodoCommand(OWNER_ID, "Task", null, null, null));

    assertThat(result.getPriority()).isEqualTo(Priority.MEDIUM);
  }

  @Test
  void createRejectsBlankTitle() {
    CreateTodoInteractor interactor = new CreateTodoInteractor(repository, clock);

    assertThatThrownBy(
            () ->
                interactor.create(new CreateTodoCommand(OWNER_ID, "  ", null, Priority.LOW, null)))
        .isInstanceOf(InvalidTodoException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void getByIdForOwnerReturnsExistingTodo() {
    GetTodoInteractor interactor = new GetTodoInteractor(repository);
    Todo todo = sampleTodo();
    when(repository.findByIdAndOwnerId(todo.getId(), OWNER_ID)).thenReturn(Optional.of(todo));

    assertThat(interactor.getByIdForOwner(todo.getId(), OWNER_ID)).isEqualTo(todo);
  }

  @Test
  void getByIdForOwnerThrowsWhenNotOwnedOrMissing() {
    GetTodoInteractor interactor = new GetTodoInteractor(repository);
    UUID id = UUID.randomUUID();
    when(repository.findByIdAndOwnerId(id, OTHER_OWNER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> interactor.getByIdForOwner(id, OTHER_OWNER_ID))
        .isInstanceOf(TodoNotFoundException.class);
  }

  @Test
  void updateRefreshesFieldsAndTimestamp() {
    Clock laterClock = Clock.fixed(Instant.parse("2026-02-02T00:00:00Z"), ZoneOffset.UTC);
    UpdateTodoInteractor interactor = new UpdateTodoInteractor(repository, laterClock);
    Todo todo = sampleTodo();
    when(repository.findByIdAndOwnerId(todo.getId(), OWNER_ID)).thenReturn(Optional.of(todo));
    when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Todo result =
        interactor.update(
            todo.getId(),
            new UpdateTodoCommand(
                OWNER_ID, "Updated", "New desc", TodoStatus.DONE, Priority.LOW, null));

    assertThat(result.getTitle()).isEqualTo("Updated");
    assertThat(result.getStatus()).isEqualTo(TodoStatus.DONE);
    assertThat(result.getUpdatedAt()).isEqualTo(Instant.parse("2026-02-02T00:00:00Z"));
  }

  @Test
  void updateThrowsWhenNotOwnedOrMissing() {
    UpdateTodoInteractor interactor = new UpdateTodoInteractor(repository, clock);
    UUID id = UUID.randomUUID();
    when(repository.findByIdAndOwnerId(id, OWNER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                interactor.update(
                    id,
                    new UpdateTodoCommand(
                        OWNER_ID, "T", null, TodoStatus.TODO, Priority.LOW, null)))
        .isInstanceOf(TodoNotFoundException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void toggleFlipsStatus() {
    ToggleTodoStatusInteractor interactor = new ToggleTodoStatusInteractor(repository, clock);
    Todo todo = sampleTodo();
    when(repository.findByIdAndOwnerId(todo.getId(), OWNER_ID)).thenReturn(Optional.of(todo));
    when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Todo result = interactor.toggle(todo.getId(), OWNER_ID);

    assertThat(result.getStatus()).isEqualTo(TodoStatus.DONE);
  }

  @Test
  void toggleThrowsWhenNotOwnedOrMissing() {
    ToggleTodoStatusInteractor interactor = new ToggleTodoStatusInteractor(repository, clock);
    UUID id = UUID.randomUUID();
    when(repository.findByIdAndOwnerId(id, OWNER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> interactor.toggle(id, OWNER_ID))
        .isInstanceOf(TodoNotFoundException.class);
  }

  @Test
  void deleteRemovesOwnedTodo() {
    DeleteTodoInteractor interactor = new DeleteTodoInteractor(repository);
    UUID id = UUID.randomUUID();
    when(repository.existsByIdAndOwnerId(id, OWNER_ID)).thenReturn(true);

    interactor.delete(id, OWNER_ID);

    verify(repository).deleteById(id);
  }

  @Test
  void deleteThrowsWhenNotOwnedOrMissing() {
    DeleteTodoInteractor interactor = new DeleteTodoInteractor(repository);
    UUID id = UUID.randomUUID();
    when(repository.existsByIdAndOwnerId(id, OWNER_ID)).thenReturn(false);

    assertThatThrownBy(() -> interactor.delete(id, OWNER_ID))
        .isInstanceOf(TodoNotFoundException.class);
    verify(repository, never()).deleteById(any());
  }

  private static Todo sampleTodo() {
    return Todo.create(OWNER_ID, "Sample", "desc", Priority.MEDIUM, null, FIXED_NOW);
  }
}
