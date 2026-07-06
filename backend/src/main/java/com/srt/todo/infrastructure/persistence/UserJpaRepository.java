package com.srt.todo.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Spring Data JPA repository backing the User domain port. */
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

  boolean existsByEmail(String email);

  boolean existsByUsername(String username);

  @Query(
      "SELECT u FROM UserJpaEntity u WHERE u.email = LOWER(:identifier) OR u.username = :identifier")
  Optional<UserJpaEntity> findByEmailOrUsername(@Param("identifier") String identifier);
}
