package com.srt.todo.application.usecase;

import com.srt.todo.domain.exception.UserNotFoundException;
import com.srt.todo.domain.model.User;
import com.srt.todo.domain.port.UserRepository;
import java.util.UUID;

/** Retrieves a user's profile, raising a not-found error when absent. */
public class GetProfileInteractor implements GetProfile {

  private final UserRepository repository;

  public GetProfileInteractor(UserRepository repository) {
    this.repository = repository;
  }

  @Override
  public User getById(UUID userId) {
    return repository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
  }
}
