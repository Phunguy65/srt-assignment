package com.srt.todo.application.usecase;

import com.srt.todo.application.command.UpdateProfileCommand;
import com.srt.todo.domain.exception.UserNotFoundException;
import com.srt.todo.domain.model.User;
import com.srt.todo.domain.port.UserRepository;

/** Updates a user's display name. */
public class UpdateProfileInteractor implements UpdateProfile {

  private final UserRepository repository;

  public UpdateProfileInteractor(UserRepository repository) {
    this.repository = repository;
  }

  @Override
  public User update(UpdateProfileCommand command) {
    User user =
        repository
            .findById(command.userId())
            .orElseThrow(() -> new UserNotFoundException(command.userId()));
    user.changeDisplayName(command.displayName());
    return repository.save(user);
  }
}
