package com.srt.todo.application.usecase;

import com.srt.todo.application.command.RegisterUserCommand;
import com.srt.todo.application.port.PasswordHasher;
import com.srt.todo.domain.exception.DuplicateUserException;
import com.srt.todo.domain.exception.InvalidUserException;
import com.srt.todo.domain.model.User;
import com.srt.todo.domain.port.UserRepository;

/**
 * Registers a new user, enforcing password length and email/username uniqueness, and storing only a
 * hashed password. Remains framework-free by depending on the {@link PasswordHasher} port.
 */
public class RegisterUserInteractor implements RegisterUser {

  private static final int MIN_PASSWORD_LENGTH = 8;

  private final UserRepository repository;
  private final PasswordHasher passwordHasher;

  public RegisterUserInteractor(UserRepository repository, PasswordHasher passwordHasher) {
    this.repository = repository;
    this.passwordHasher = passwordHasher;
  }

  @Override
  public User register(RegisterUserCommand command) {
    requireMinimumPasswordLength(command.password());
    String normalizedEmail = normalizeEmail(command.email());
    String normalizedUsername = normalizeUsername(command.username());
    if (repository.existsByEmail(normalizedEmail)) {
      throw new DuplicateUserException("Email is already registered");
    }
    if (repository.existsByUsername(normalizedUsername)) {
      throw new DuplicateUserException("Username is already taken");
    }
    User user =
        User.create(
            command.email(),
            command.username(),
            command.displayName(),
            passwordHasher.hash(command.password()));
    return repository.save(user);
  }

  private static void requireMinimumPasswordLength(String password) {
    if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
      throw new InvalidUserException(
          "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
    }
  }

  private static String normalizeEmail(String email) {
    return email == null ? "" : email.strip().toLowerCase();
  }

  private static String normalizeUsername(String username) {
    return username == null ? "" : username.strip();
  }
}
