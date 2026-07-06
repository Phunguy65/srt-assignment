package com.srt.todo.domain.model;

import com.srt.todo.domain.exception.InvalidUserException;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Core User domain entity. Framework-agnostic POJO that enforces its own invariants and exposes
 * explicit factory helpers. The password hash is treated as opaque and never validated for format.
 */
public final class User {

  private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
  private static final int USERNAME_MAX_LENGTH = 50;
  private static final int DISPLAY_NAME_MAX_LENGTH = 100;

  private final UUID id;
  private String email;
  private String username;
  private String displayName;
  private String passwordHash;

  private User(UUID id, String email, String username, String displayName, String passwordHash) {
    this.id = id;
    this.email = email;
    this.username = username;
    this.displayName = displayName;
    this.passwordHash = passwordHash;
  }

  /** Rehydrates a User from persisted state without re-validating stored values. */
  public static User restore(
      UUID id, String email, String username, String displayName, String passwordHash) {
    return new User(id, email, username, displayName, passwordHash);
  }

  /** Creates a new User with a generated id and validated identity fields. */
  public static User create(
      String email, String username, String displayName, String passwordHash) {
    String normalizedEmail = validateEmail(email);
    String normalizedUsername = validateUsername(username);
    String normalizedDisplayName = validateDisplayName(displayName);
    return new User(
        UUID.randomUUID(),
        normalizedEmail,
        normalizedUsername,
        normalizedDisplayName,
        requirePasswordHash(passwordHash));
  }

  /** Updates the display name after validation. */
  public void changeDisplayName(String displayName) {
    this.displayName = validateDisplayName(displayName);
  }

  /** Replaces the stored password hash. */
  public void changePasswordHash(String passwordHash) {
    this.passwordHash = requirePasswordHash(passwordHash);
  }

  private static String validateEmail(String email) {
    if (email == null || email.isBlank()) {
      throw new InvalidUserException("Email must not be blank");
    }
    String trimmed = email.strip();
    if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
      throw new InvalidUserException("Email must be a valid address");
    }
    return trimmed.toLowerCase();
  }

  private static String validateUsername(String username) {
    if (username == null || username.isBlank()) {
      throw new InvalidUserException("Username must not be blank");
    }
    String trimmed = username.strip();
    if (trimmed.length() > USERNAME_MAX_LENGTH) {
      throw new InvalidUserException(
          "Username must not exceed " + USERNAME_MAX_LENGTH + " characters");
    }
    return trimmed;
  }

  private static String validateDisplayName(String displayName) {
    if (displayName == null || displayName.isBlank()) {
      throw new InvalidUserException("Display name must not be blank");
    }
    String trimmed = displayName.strip();
    if (trimmed.length() > DISPLAY_NAME_MAX_LENGTH) {
      throw new InvalidUserException(
          "Display name must not exceed " + DISPLAY_NAME_MAX_LENGTH + " characters");
    }
    return trimmed;
  }

  private static String requirePasswordHash(String passwordHash) {
    if (passwordHash == null || passwordHash.isBlank()) {
      throw new InvalidUserException("Password hash must not be blank");
    }
    return passwordHash;
  }

  public UUID getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getUsername() {
    return username;
  }

  public String getDisplayName() {
    return displayName;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof User user)) {
      return false;
    }
    return Objects.equals(id, user.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
