package com.srt.todo.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.srt.todo.domain.model.User;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@Import(UserRepositoryAdapter.class)
class UserRepositoryAdapterTest {

  @Autowired private UserRepositoryAdapter adapter;

  @BeforeEach
  void setUp() {
    adapter.save(User.create("alice@example.com", "alice", "Alice", "hashed"));
  }

  @Test
  void saveAndFindByIdRoundTrips() {
    User saved = adapter.save(User.create("bob@example.com", "bob", "Bob", "hashed"));

    Optional<User> found = adapter.findById(saved.getId());

    assertThat(found).isPresent();
    assertThat(found.get().getUsername()).isEqualTo("bob");
  }

  @Test
  void findByEmailOrUsernameMatchesEmailCaseInsensitively() {
    Optional<User> found = adapter.findByEmailOrUsername("ALICE@EXAMPLE.COM");

    assertThat(found).isPresent();
    assertThat(found.get().getUsername()).isEqualTo("alice");
  }

  @Test
  void findByEmailOrUsernameMatchesUsername() {
    Optional<User> found = adapter.findByEmailOrUsername("alice");

    assertThat(found).isPresent();
    assertThat(found.get().getEmail()).isEqualTo("alice@example.com");
  }

  @Test
  void findByEmailOrUsernameReturnsEmptyWhenUnknown() {
    assertThat(adapter.findByEmailOrUsername("ghost")).isEmpty();
  }

  @Test
  void existsByEmailAndUsernameReflectStoredUsers() {
    assertThat(adapter.existsByEmail("alice@example.com")).isTrue();
    assertThat(adapter.existsByUsername("alice")).isTrue();
    assertThat(adapter.existsByEmail("nobody@example.com")).isFalse();
    assertThat(adapter.existsByUsername("nobody")).isFalse();
  }
}
