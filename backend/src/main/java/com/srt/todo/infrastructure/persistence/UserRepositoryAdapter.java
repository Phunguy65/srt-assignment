package com.srt.todo.infrastructure.persistence;

import com.srt.todo.domain.model.User;
import com.srt.todo.domain.port.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/**
 * Infrastructure adapter implementing the domain {@link UserRepository} port using Spring Data JPA,
 * translating between domain and persistence models both ways.
 */
@Repository
public class UserRepositoryAdapter implements UserRepository {

  private final UserJpaRepository jpaRepository;

  public UserRepositoryAdapter(UserJpaRepository jpaRepository) {
    this.jpaRepository = jpaRepository;
  }

  @Override
  public User save(User user) {
    UserJpaEntity saved = jpaRepository.save(toEntity(user));
    return toDomain(saved);
  }

  @Override
  public Optional<User> findById(UUID id) {
    return jpaRepository.findById(id).map(UserRepositoryAdapter::toDomain);
  }

  @Override
  public Optional<User> findByEmailOrUsername(String identifier) {
    return jpaRepository.findByEmailOrUsername(identifier).map(UserRepositoryAdapter::toDomain);
  }

  @Override
  public boolean existsByEmail(String email) {
    return jpaRepository.existsByEmail(email);
  }

  @Override
  public boolean existsByUsername(String username) {
    return jpaRepository.existsByUsername(username);
  }

  private static UserJpaEntity toEntity(User user) {
    return new UserJpaEntity(
        user.getId(),
        user.getEmail(),
        user.getUsername(),
        user.getDisplayName(),
        user.getPasswordHash());
  }

  private static User toDomain(UserJpaEntity entity) {
    return User.restore(
        entity.getId(),
        entity.getEmail(),
        entity.getUsername(),
        entity.getDisplayName(),
        entity.getPasswordHash());
  }
}
