package com.srt.todo.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.srt.todo.application.command.AuthenticateUserCommand;
import com.srt.todo.application.command.ChangePasswordCommand;
import com.srt.todo.application.command.RegisterUserCommand;
import com.srt.todo.application.command.UpdateProfileCommand;
import com.srt.todo.application.port.PasswordHasher;
import com.srt.todo.domain.exception.DuplicateUserException;
import com.srt.todo.domain.exception.InvalidCredentialsException;
import com.srt.todo.domain.exception.InvalidUserException;
import com.srt.todo.domain.exception.UserNotFoundException;
import com.srt.todo.domain.model.User;
import com.srt.todo.domain.port.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserInteractorsTest {

  @Mock private UserRepository repository;
  @Mock private PasswordHasher passwordHasher;

  @Test
  void registerHashesPasswordAndPersistsUser() {
    RegisterUserInteractor interactor = new RegisterUserInteractor(repository, passwordHasher);
    when(repository.existsByEmail("alice@example.com")).thenReturn(false);
    when(repository.existsByUsername("alice")).thenReturn(false);
    when(passwordHasher.hash("password123")).thenReturn("hashed");
    when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    User result =
        interactor.register(
            new RegisterUserCommand("Alice@example.com", "alice", "Alice", "password123"));

    ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
    verify(repository).save(captor.capture());
    assertThat(captor.getValue().getPasswordHash()).isEqualTo("hashed");
    assertThat(result.getEmail()).isEqualTo("alice@example.com");
  }

  @Test
  void registerRejectsShortPassword() {
    RegisterUserInteractor interactor = new RegisterUserInteractor(repository, passwordHasher);

    assertThatThrownBy(
            () ->
                interactor.register(
                    new RegisterUserCommand("alice@example.com", "alice", "Alice", "short")))
        .isInstanceOf(InvalidUserException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void registerRejectsDuplicateEmail() {
    RegisterUserInteractor interactor = new RegisterUserInteractor(repository, passwordHasher);
    when(repository.existsByEmail("alice@example.com")).thenReturn(true);

    assertThatThrownBy(
            () ->
                interactor.register(
                    new RegisterUserCommand("alice@example.com", "alice", "Alice", "password123")))
        .isInstanceOf(DuplicateUserException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void registerRejectsDuplicateUsername() {
    RegisterUserInteractor interactor = new RegisterUserInteractor(repository, passwordHasher);
    when(repository.existsByEmail("alice@example.com")).thenReturn(false);
    when(repository.existsByUsername("alice")).thenReturn(true);

    assertThatThrownBy(
            () ->
                interactor.register(
                    new RegisterUserCommand("alice@example.com", "alice", "Alice", "password123")))
        .isInstanceOf(DuplicateUserException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void authenticateReturnsUserOnValidCredentials() {
    AuthenticateUserInteractor interactor =
        new AuthenticateUserInteractor(repository, passwordHasher);
    User user = User.create("alice@example.com", "alice", "Alice", "hashed");
    when(repository.findByEmailOrUsername("alice")).thenReturn(Optional.of(user));
    when(passwordHasher.matches("password123", "hashed")).thenReturn(true);

    User result = interactor.authenticate(new AuthenticateUserCommand("alice", "password123"));

    assertThat(result).isEqualTo(user);
  }

  @Test
  void authenticateThrowsWhenIdentifierUnknown() {
    AuthenticateUserInteractor interactor =
        new AuthenticateUserInteractor(repository, passwordHasher);
    when(repository.findByEmailOrUsername("ghost")).thenReturn(Optional.empty());

    assertThatThrownBy(
            () -> interactor.authenticate(new AuthenticateUserCommand("ghost", "password123")))
        .isInstanceOf(InvalidCredentialsException.class);
  }

  @Test
  void authenticateThrowsWhenPasswordWrong() {
    AuthenticateUserInteractor interactor =
        new AuthenticateUserInteractor(repository, passwordHasher);
    User user = User.create("alice@example.com", "alice", "Alice", "hashed");
    when(repository.findByEmailOrUsername("alice")).thenReturn(Optional.of(user));
    when(passwordHasher.matches("wrong", "hashed")).thenReturn(false);

    assertThatThrownBy(() -> interactor.authenticate(new AuthenticateUserCommand("alice", "wrong")))
        .isInstanceOf(InvalidCredentialsException.class);
  }

  @Test
  void getProfileReturnsUser() {
    GetProfileInteractor interactor = new GetProfileInteractor(repository);
    User user = User.create("alice@example.com", "alice", "Alice", "hashed");
    when(repository.findById(user.getId())).thenReturn(Optional.of(user));

    assertThat(interactor.getById(user.getId())).isEqualTo(user);
  }

  @Test
  void getProfileThrowsWhenMissing() {
    GetProfileInteractor interactor = new GetProfileInteractor(repository);
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> interactor.getById(id)).isInstanceOf(UserNotFoundException.class);
  }

  @Test
  void updateProfileChangesDisplayName() {
    UpdateProfileInteractor interactor = new UpdateProfileInteractor(repository);
    User user = User.create("alice@example.com", "alice", "Alice", "hashed");
    when(repository.findById(user.getId())).thenReturn(Optional.of(user));
    when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    User result = interactor.update(new UpdateProfileCommand(user.getId(), "Alice Cooper"));

    assertThat(result.getDisplayName()).isEqualTo("Alice Cooper");
  }

  @Test
  void changePasswordUpdatesHashWhenCurrentMatches() {
    ChangePasswordInteractor interactor = new ChangePasswordInteractor(repository, passwordHasher);
    User user = User.create("alice@example.com", "alice", "Alice", "old-hash");
    when(repository.findById(user.getId())).thenReturn(Optional.of(user));
    when(passwordHasher.matches("current123", "old-hash")).thenReturn(true);
    when(passwordHasher.hash("newpassword")).thenReturn("new-hash");
    when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    interactor.change(new ChangePasswordCommand(user.getId(), "current123", "newpassword"));

    assertThat(user.getPasswordHash()).isEqualTo("new-hash");
    verify(repository).save(user);
  }

  @Test
  void changePasswordRejectsWrongCurrentPassword() {
    ChangePasswordInteractor interactor = new ChangePasswordInteractor(repository, passwordHasher);
    User user = User.create("alice@example.com", "alice", "Alice", "old-hash");
    when(repository.findById(user.getId())).thenReturn(Optional.of(user));
    when(passwordHasher.matches("wrong", "old-hash")).thenReturn(false);

    assertThatThrownBy(
            () ->
                interactor.change(new ChangePasswordCommand(user.getId(), "wrong", "newpassword")))
        .isInstanceOf(InvalidCredentialsException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void changePasswordRejectsShortNewPassword() {
    ChangePasswordInteractor interactor = new ChangePasswordInteractor(repository, passwordHasher);
    User user = User.create("alice@example.com", "alice", "Alice", "old-hash");
    when(repository.findById(user.getId())).thenReturn(Optional.of(user));
    when(passwordHasher.matches("current123", "old-hash")).thenReturn(true);

    assertThatThrownBy(
            () -> interactor.change(new ChangePasswordCommand(user.getId(), "current123", "short")))
        .isInstanceOf(InvalidUserException.class);
    verify(repository, never()).save(any());
  }
}
