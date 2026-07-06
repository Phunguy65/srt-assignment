package com.srt.todo.infrastructure.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** Spring Data JPA repository backing the Todo domain port, with dynamic query support. */
public interface TodoJpaRepository
    extends JpaRepository<TodoJpaEntity, UUID>, JpaSpecificationExecutor<TodoJpaEntity> {}
