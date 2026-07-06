package com.srt.todo.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.model.TodoStatus;
import com.srt.todo.domain.port.PageResult;
import com.srt.todo.domain.port.SortDirection;
import com.srt.todo.domain.port.TodoQuery;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@Import(TodoRepositoryAdapter.class)
class TodoRepositoryAdapterTest {

  @Autowired private TodoRepositoryAdapter adapter;

  private Instant base;

  @BeforeEach
  void setUp() {
    base = Instant.parse("2026-01-01T00:00:00Z");
    adapter.save(todo("Write report", TodoStatus.TODO, Priority.HIGH, base));
    adapter.save(todo("Read book", TodoStatus.DONE, Priority.LOW, base.plus(1, ChronoUnit.HOURS)));
    adapter.save(
        todo("Report bug", TodoStatus.TODO, Priority.MEDIUM, base.plus(2, ChronoUnit.HOURS)));
  }

  @Test
  void saveAndFindByIdRoundTrips() {
    Todo saved = adapter.save(todo("Persist me", TodoStatus.TODO, Priority.LOW, base));

    Optional<Todo> found = adapter.findById(saved.getId());

    assertThat(found).isPresent();
    assertThat(found.get().getTitle()).isEqualTo("Persist me");
  }

  @Test
  void searchFiltersByStatus() {
    PageResult<Todo> result =
        adapter.search(
            new TodoQuery(TodoStatus.DONE, null, null, 0, 10, "createdAt", SortDirection.DESC));

    assertThat(result.content()).hasSize(1);
    assertThat(result.content().getFirst().getTitle()).isEqualTo("Read book");
  }

  @Test
  void searchByTitleIsCaseInsensitive() {
    PageResult<Todo> result =
        adapter.search(new TodoQuery(null, null, "REPORT", 0, 10, "createdAt", SortDirection.DESC));

    assertThat(result.content()).hasSize(2);
  }

  @Test
  void searchFiltersByPriority() {
    PageResult<Todo> result =
        adapter.search(
            new TodoQuery(null, Priority.HIGH, null, 0, 10, "createdAt", SortDirection.DESC));

    assertThat(result.content()).hasSize(1);
    assertThat(result.content().getFirst().getTitle()).isEqualTo("Write report");
  }

  @Test
  void searchPaginatesAndSortsByCreatedAtDesc() {
    PageResult<Todo> firstPage =
        adapter.search(new TodoQuery(null, null, null, 0, 2, "createdAt", SortDirection.DESC));

    assertThat(firstPage.totalElements()).isEqualTo(3);
    assertThat(firstPage.totalPages()).isEqualTo(2);
    assertThat(firstPage.content()).hasSize(2);
    assertThat(firstPage.content().getFirst().getTitle()).isEqualTo("Report bug");
  }

  @Test
  void deleteRemovesTodo() {
    Todo saved = adapter.save(todo("Delete me", TodoStatus.TODO, Priority.LOW, base));

    adapter.deleteById(saved.getId());

    assertThat(adapter.existsById(saved.getId())).isFalse();
  }

  private static Todo todo(String title, TodoStatus status, Priority priority, Instant createdAt) {
    return Todo.restore(
        UUID.randomUUID(), title, null, status, priority, null, createdAt, createdAt);
  }
}
