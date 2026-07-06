package com.srt.todo.application.usecase;

import com.srt.todo.application.command.ChangePasswordCommand;
import com.srt.todo.application.port.PasswordHasher;
import com.srt.todo.domain.exception.InvalidCredentialsException;
import com.srt.todo.domain.exception.InvalidUserException;
import com.srt.todo.domain.exception.UserNotFoundException;
import com.srt.todo.domain.model.User;
import com.srt.todo.domain.port.UserRepository;

/**
 * Changes a user's password after verifying the current password and enforcing the minimum length
 * on the new password. Stays framework-free via the {@link PasswordHasher} port.
 */
public class ChangePasswordInteractor implements ChangePassword {

  private static final int MIN_PASSWORD_LENGTH = 8;

  private final UserRepository repository;
  private final PasswordHasher passwordHasher;

  public ChangePasswordInteractor(UserRepository repository, PasswordHasher passwordHasher) {
    this.repository = repository;
    this.passwordHasher = passwordHasher;
  }

  @Override
  public void change(ChangePasswordCommand command) {
    User user =
        repository
            .findById(command.userId())
            .orElseThrow(() -> new UserNotFoundException(command.userId()));
    if (!passwordHasher.matches(command.currentPassword(), user.getPasswordHash())) {
      throw new InvalidCredentialsException();
    }
    requireMinimumPasswordLength(command.newPassword());
    user.changePasswordHash(passwordHasher.hash(command.newPassword()));
    repository.save(user);
  }

  private static void requireMinimumPasswordLength(String password) {
    if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
      throw new InvalidUserException(
          "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
    }
  }
}
