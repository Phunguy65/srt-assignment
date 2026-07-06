package com.srt.todo.domain.port;

import com.srt.todo.domain.model.User;
import java.util.Optional;
import java.util.UUID;

/**
 * Domain port for User persistence. Implemented by an infrastructure adapter. Depends only on
 * domain types; no framework leakage.
 */
public interface UserRepository {

  User save(User user);

  Optional<User> findById(UUID id);

  Optional<User> findByEmailOrUsername(String identifier);

  boolean existsByEmail(String email);

  boolean existsByUsername(String username);
}
