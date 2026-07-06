package com.srt.todo.infrastructure.web.dto;

import com.srt.todo.domain.model.User;
import java.util.UUID;

/** Response representation of a user's profile. Never carries the password or its hash. */
public record UserResponse(UUID id, String email, String username, String displayName) {

  public static UserResponse from(User user) {
    return new UserResponse(
        user.getId(), user.getEmail(), user.getUsername(), user.getDisplayName());
  }
}
