package com.srt.todo.application.usecase;

import com.srt.todo.application.command.AuthenticateUserCommand;
import com.srt.todo.application.port.PasswordHasher;
import com.srt.todo.domain.exception.InvalidCredentialsException;
import com.srt.todo.domain.model.User;
import com.srt.todo.domain.port.UserRepository;

/**
 * Authenticates a user by an identifier matching either email or username, verifying the password
 * against the stored hash. Throws {@link InvalidCredentialsException} for both unknown identifiers
 * and wrong passwords to avoid leaking which one failed.
 */
public class AuthenticateUserInteractor implements AuthenticateUser {

  private final UserRepository repository;
  private final PasswordHasher passwordHasher;

  public AuthenticateUserInteractor(UserRepository repository, PasswordHasher passwordHasher) {
    this.repository = repository;
    this.passwordHasher = passwordHasher;
  }

  @Override
  public User authenticate(AuthenticateUserCommand command) {
    User user =
        repository
            .findByEmailOrUsername(normalizeIdentifier(command.identifier()))
            .orElseThrow(InvalidCredentialsException::new);
    if (!passwordHasher.matches(command.password(), user.getPasswordHash())) {
      throw new InvalidCredentialsException();
    }
    return user;
  }

  private static String normalizeIdentifier(String identifier) {
    return identifier == null ? "" : identifier.strip();
  }
}
