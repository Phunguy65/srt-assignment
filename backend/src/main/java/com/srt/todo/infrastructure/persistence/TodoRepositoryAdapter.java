package com.srt.todo.infrastructure.persistence;

import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.PageResult;
import com.srt.todo.domain.port.SortDirection;
import com.srt.todo.domain.port.TodoQuery;
import com.srt.todo.domain.port.TodoRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

/**
 * Infrastructure adapter implementing the domain {@link TodoRepository} port using Spring Data JPA,
 * translating between domain and persistence models and paging types.
 */
@Repository
public class TodoRepositoryAdapter implements TodoRepository {

  private static final List<String> ALLOWED_SORT_FIELDS =
      List.of("createdAt", "updatedAt", "title", "dueDate", "priority", "status");

  private final TodoJpaRepository jpaRepository;

  public TodoRepositoryAdapter(TodoJpaRepository jpaRepository) {
    this.jpaRepository = jpaRepository;
  }

  @Override
  public Todo save(Todo todo) {
    TodoJpaEntity saved = jpaRepository.save(toEntity(todo));
    return toDomain(saved);
  }

  @Override
  public Optional<Todo> findByIdAndOwnerId(UUID id, UUID ownerId) {
    return jpaRepository.findByIdAndOwnerId(id, ownerId).map(TodoRepositoryAdapter::toDomain);
  }

  @Override
  public boolean existsByIdAndOwnerId(UUID id, UUID ownerId) {
    return jpaRepository.existsByIdAndOwnerId(id, ownerId);
  }

  @Override
  public void deleteById(UUID id) {
    jpaRepository.deleteById(id);
  }

  @Override
  public PageResult<Todo> search(TodoQuery query) {
    Specification<TodoJpaEntity> specification =
        TodoSpecifications.hasOwner(query.ownerId())
            .and(TodoSpecifications.hasStatus(query.status()))
            .and(TodoSpecifications.hasPriority(query.priority()))
            .and(TodoSpecifications.titleContainsIgnoreCase(query.search()));

    Page<TodoJpaEntity> page = jpaRepository.findAll(specification, toPageRequest(query));

    List<Todo> content = page.getContent().stream().map(TodoRepositoryAdapter::toDomain).toList();
    return new PageResult<>(
        content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
  }

  private static PageRequest toPageRequest(TodoQuery query) {
    String sortField =
        ALLOWED_SORT_FIELDS.contains(query.sortField()) ? query.sortField() : "createdAt";
    Sort.Direction direction =
        query.sortDirection() == SortDirection.ASC ? Sort.Direction.ASC : Sort.Direction.DESC;
    return PageRequest.of(query.page(), query.size(), Sort.by(direction, sortField));
  }

  private static TodoJpaEntity toEntity(Todo todo) {
    return new TodoJpaEntity(
        todo.getId(),
        todo.getOwnerId(),
        todo.getTitle(),
        todo.getDescription(),
        todo.getStatus(),
        todo.getPriority(),
        todo.getDueDate(),
        todo.getCreatedAt(),
        todo.getUpdatedAt());
  }

  private static Todo toDomain(TodoJpaEntity entity) {
    return Todo.restore(
        entity.getId(),
        entity.getOwnerId(),
        entity.getTitle(),
        entity.getDescription(),
        entity.getStatus(),
        entity.getPriority(),
        entity.getDueDate(),
        entity.getCreatedAt(),
        entity.getUpdatedAt());
  }
}
