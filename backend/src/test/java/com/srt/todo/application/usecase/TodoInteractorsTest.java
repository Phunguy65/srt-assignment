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

  @Mock private TodoRepository repository;

  private Clock clock;

  @BeforeEach
  void setUp() {
    clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
  }

  @Test
  void createPersistsTodoWithDefaultStatusAndTimestamps() {
    CreateTodoInteractor interactor = new CreateTodoInteractor(repository, clock);
    when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Todo result =
        interactor.create(new CreateTodoCommand("Write report", "Quarterly", Priority.HIGH, null));

    ArgumentCaptor<Todo> captor = ArgumentCaptor.forClass(Todo.class);
    verify(repository).save(captor.capture());
    Todo saved = captor.getValue();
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

    Todo result = interactor.create(new CreateTodoCommand("Task", null, null, null));

    assertThat(result.getPriority()).isEqualTo(Priority.MEDIUM);
  }

  @Test
  void createRejectsBlankTitle() {
    CreateTodoInteractor interactor = new CreateTodoInteractor(repository, clock);

    assertThatThrownBy(
            () -> interactor.create(new CreateTodoCommand("  ", null, Priority.LOW, null)))
        .isInstanceOf(InvalidTodoException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void getByIdReturnsExistingTodo() {
    GetTodoInteractor interactor = new GetTodoInteractor(repository);
    Todo todo = sampleTodo();
    when(repository.findById(todo.getId())).thenReturn(Optional.of(todo));

    assertThat(interactor.getById(todo.getId())).isEqualTo(todo);
  }

  @Test
  void getByIdThrowsWhenMissing() {
    GetTodoInteractor interactor = new GetTodoInteractor(repository);
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> interactor.getById(id)).isInstanceOf(TodoNotFoundException.class);
  }

  @Test
  void updateRefreshesFieldsAndTimestamp() {
    Clock laterClock = Clock.fixed(Instant.parse("2026-02-02T00:00:00Z"), ZoneOffset.UTC);
    UpdateTodoInteractor interactor = new UpdateTodoInteractor(repository, laterClock);
    Todo todo = sampleTodo();
    when(repository.findById(todo.getId())).thenReturn(Optional.of(todo));
    when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Todo result =
        interactor.update(
            todo.getId(),
            new UpdateTodoCommand("Updated", "New desc", TodoStatus.DONE, Priority.LOW, null));

    assertThat(result.getTitle()).isEqualTo("Updated");
    assertThat(result.getStatus()).isEqualTo(TodoStatus.DONE);
    assertThat(result.getUpdatedAt()).isEqualTo(Instant.parse("2026-02-02T00:00:00Z"));
  }

  @Test
  void updateThrowsWhenMissing() {
    UpdateTodoInteractor interactor = new UpdateTodoInteractor(repository, clock);
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                interactor.update(
                    id, new UpdateTodoCommand("T", null, TodoStatus.TODO, Priority.LOW, null)))
        .isInstanceOf(TodoNotFoundException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void toggleFlipsStatus() {
    ToggleTodoStatusInteractor interactor = new ToggleTodoStatusInteractor(repository, clock);
    Todo todo = sampleTodo();
    when(repository.findById(todo.getId())).thenReturn(Optional.of(todo));
    when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Todo result = interactor.toggle(todo.getId());

    assertThat(result.getStatus()).isEqualTo(TodoStatus.DONE);
  }

  @Test
  void toggleThrowsWhenMissing() {
    ToggleTodoStatusInteractor interactor = new ToggleTodoStatusInteractor(repository, clock);
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> interactor.toggle(id)).isInstanceOf(TodoNotFoundException.class);
  }

  @Test
  void deleteRemovesExistingTodo() {
    DeleteTodoInteractor interactor = new DeleteTodoInteractor(repository);
    UUID id = UUID.randomUUID();
    when(repository.existsById(id)).thenReturn(true);

    interactor.delete(id);

    verify(repository).deleteById(id);
  }

  @Test
  void deleteThrowsWhenMissing() {
    DeleteTodoInteractor interactor = new DeleteTodoInteractor(repository);
    UUID id = UUID.randomUUID();
    when(repository.existsById(id)).thenReturn(false);

    assertThatThrownBy(() -> interactor.delete(id)).isInstanceOf(TodoNotFoundException.class);
    verify(repository, never()).deleteById(any());
  }

  private static Todo sampleTodo() {
    return Todo.create("Sample", "desc", Priority.MEDIUM, null, FIXED_NOW);
  }
}
