package com.srt.todo.infrastructure.persistence;

import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.TodoStatus;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

/** Reusable JPA Specifications for filtering and searching Todos. */
public final class TodoSpecifications {

  private TodoSpecifications() {}

  public static Specification<TodoJpaEntity> hasOwner(UUID ownerId) {
    return (root, query, cb) ->
        ownerId == null ? cb.conjunction() : cb.equal(root.get("ownerId"), ownerId);
  }

  public static Specification<TodoJpaEntity> hasStatus(TodoStatus status) {
    return (root, query, cb) ->
        status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
  }

  public static Specification<TodoJpaEntity> hasPriority(Priority priority) {
    return (root, query, cb) ->
        priority == null ? cb.conjunction() : cb.equal(root.get("priority"), priority);
  }

  public static Specification<TodoJpaEntity> titleContainsIgnoreCase(String search) {
    return (root, query, cb) -> {
      if (search == null || search.isBlank()) {
        return cb.conjunction();
      }
      String pattern = "%" + search.strip().toLowerCase() + "%";
      return cb.like(cb.lower(root.get("title")), pattern);
    };
  }
}
