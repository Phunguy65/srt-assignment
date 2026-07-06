package com.srt.todo.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.srt.todo.domain.exception.InvalidUserException;
import org.junit.jupiter.api.Test;

class UserTest {

  @Test
  void createNormalizesEmailToLowercaseAndTrims() {
    User user = User.create("  Alice@Example.COM ", "alice", "Alice", "hashed");

    assertThat(user.getEmail()).isEqualTo("alice@example.com");
    assertThat(user.getUsername()).isEqualTo("alice");
    assertThat(user.getDisplayName()).isEqualTo("Alice");
    assertThat(user.getId()).isNotNull();
  }

  @Test
  void createRejectsInvalidEmail() {
    assertThatThrownBy(() -> User.create("not-an-email", "alice", "Alice", "hashed"))
        .isInstanceOf(InvalidUserException.class);
  }

  @Test
  void createRejectsBlankUsername() {
    assertThatThrownBy(() -> User.create("alice@example.com", "  ", "Alice", "hashed"))
        .isInstanceOf(InvalidUserException.class);
  }

  @Test
  void createRejectsBlankDisplayName() {
    assertThatThrownBy(() -> User.create("alice@example.com", "alice", " ", "hashed"))
        .isInstanceOf(InvalidUserException.class);
  }

  @Test
  void createRejectsBlankPasswordHash() {
    assertThatThrownBy(() -> User.create("alice@example.com", "alice", "Alice", " "))
        .isInstanceOf(InvalidUserException.class);
  }

  @Test
  void changeDisplayNameValidatesNewValue() {
    User user = User.create("alice@example.com", "alice", "Alice", "hashed");

    user.changeDisplayName("Alice Cooper");
    assertThat(user.getDisplayName()).isEqualTo("Alice Cooper");

    assertThatThrownBy(() -> user.changeDisplayName("  ")).isInstanceOf(InvalidUserException.class);
  }

  @Test
  void changePasswordHashRejectsBlank() {
    User user = User.create("alice@example.com", "alice", "Alice", "hashed");

    user.changePasswordHash("new-hash");
    assertThat(user.getPasswordHash()).isEqualTo("new-hash");

    assertThatThrownBy(() -> user.changePasswordHash("")).isInstanceOf(InvalidUserException.class);
  }

  @Test
  void restoreDoesNotValidateStoredValues() {
    User user = User.restore(java.util.UUID.randomUUID(), "raw", "u", "d", "h");

    assertThat(user.getEmail()).isEqualTo("raw");
  }
}
