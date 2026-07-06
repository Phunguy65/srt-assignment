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

  private static final UUID OWNER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
  private static final UUID OTHER_OWNER_ID =
      UUID.fromString("00000000-0000-0000-0000-0000000000b2");

  @Autowired private TodoRepositoryAdapter adapter;

  private Instant base;

  @BeforeEach
  void setUp() {
    base = Instant.parse("2026-01-01T00:00:00Z");
    adapter.save(todo(OWNER_ID, "Write report", TodoStatus.TODO, Priority.HIGH, base));
    adapter.save(
        todo(OWNER_ID, "Read book", TodoStatus.DONE, Priority.LOW, base.plus(1, ChronoUnit.HOURS)));
    adapter.save(
        todo(
            OWNER_ID,
            "Report bug",
            TodoStatus.TODO,
            Priority.MEDIUM,
            base.plus(2, ChronoUnit.HOURS)));
    adapter.save(todo(OTHER_OWNER_ID, "Other owner task", TodoStatus.TODO, Priority.HIGH, base));
  }

  @Test
  void saveAndFindByIdForOwnerRoundTrips() {
    Todo saved = adapter.save(todo(OWNER_ID, "Persist me", TodoStatus.TODO, Priority.LOW, base));

    Optional<Todo> found = adapter.findByIdAndOwnerId(saved.getId(), OWNER_ID);

    assertThat(found).isPresent();
    assertThat(found.get().getTitle()).isEqualTo("Persist me");
    assertThat(found.get().getOwnerId()).isEqualTo(OWNER_ID);
  }

  @Test
  void findByIdForOtherOwnerReturnsEmpty() {
    Todo saved = adapter.save(todo(OWNER_ID, "Owned", TodoStatus.TODO, Priority.LOW, base));

    assertThat(adapter.findByIdAndOwnerId(saved.getId(), OTHER_OWNER_ID)).isEmpty();
  }

  @Test
  void searchOnlyReturnsOwnerTodos() {
    PageResult<Todo> result =
        adapter.search(
            new TodoQuery(OWNER_ID, null, null, null, 0, 10, "createdAt", SortDirection.DESC));

    assertThat(result.totalElements()).isEqualTo(3);
    assertThat(result.content()).extracting(Todo::getOwnerId).containsOnly(OWNER_ID);
  }

  @Test
  void searchFiltersByStatusWithinOwner() {
    PageResult<Todo> result =
        adapter.search(
            new TodoQuery(
                OWNER_ID, TodoStatus.DONE, null, null, 0, 10, "createdAt", SortDirection.DESC));

    assertThat(result.content()).hasSize(1);
    assertThat(result.content().getFirst().getTitle()).isEqualTo("Read book");
  }

  @Test
  void searchByTitleIsCaseInsensitiveWithinOwner() {
    PageResult<Todo> result =
        adapter.search(
            new TodoQuery(OWNER_ID, null, null, "REPORT", 0, 10, "createdAt", SortDirection.DESC));

    assertThat(result.content()).hasSize(2);
  }

  @Test
  void searchFiltersByPriorityWithinOwner() {
    PageResult<Todo> result =
        adapter.search(
            new TodoQuery(
                OWNER_ID, null, Priority.HIGH, null, 0, 10, "createdAt", SortDirection.DESC));

    assertThat(result.content()).hasSize(1);
    assertThat(result.content().getFirst().getTitle()).isEqualTo("Write report");
  }

  @Test
  void searchPaginatesAndSortsByCreatedAtDesc() {
    PageResult<Todo> firstPage =
        adapter.search(
            new TodoQuery(OWNER_ID, null, null, null, 0, 2, "createdAt", SortDirection.DESC));

    assertThat(firstPage.totalElements()).isEqualTo(3);
    assertThat(firstPage.totalPages()).isEqualTo(2);
    assertThat(firstPage.content()).hasSize(2);
    assertThat(firstPage.content().getFirst().getTitle()).isEqualTo("Report bug");
  }

  @Test
  void existsAndDeleteAreOwnerScoped() {
    Todo saved = adapter.save(todo(OWNER_ID, "Delete me", TodoStatus.TODO, Priority.LOW, base));

    assertThat(adapter.existsByIdAndOwnerId(saved.getId(), OTHER_OWNER_ID)).isFalse();
    assertThat(adapter.existsByIdAndOwnerId(saved.getId(), OWNER_ID)).isTrue();

    adapter.deleteById(saved.getId());

    assertThat(adapter.existsByIdAndOwnerId(saved.getId(), OWNER_ID)).isFalse();
  }

  private static Todo todo(
      UUID ownerId, String title, TodoStatus status, Priority priority, Instant createdAt) {
    return Todo.restore(
        UUID.randomUUID(), ownerId, title, null, status, priority, null, createdAt, createdAt);
  }
}
