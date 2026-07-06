package com.srt.todo.infrastructure.web;

import com.srt.todo.application.command.ChangePasswordCommand;
import com.srt.todo.application.command.UpdateProfileCommand;
import com.srt.todo.application.usecase.ChangePassword;
import com.srt.todo.application.usecase.GetProfile;
import com.srt.todo.application.usecase.UpdateProfile;
import com.srt.todo.domain.model.User;
import com.srt.todo.infrastructure.security.CurrentUserResolver;
import com.srt.todo.infrastructure.web.dto.ChangePasswordRequest;
import com.srt.todo.infrastructure.web.dto.UpdateProfileRequest;
import com.srt.todo.infrastructure.web.dto.UserResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for the authenticated user's profile under /api/users/me. */
@RestController
@RequestMapping("/api/users/me")
public class UserController {

  private final GetProfile getProfile;
  private final UpdateProfile updateProfile;
  private final ChangePassword changePassword;
  private final CurrentUserResolver currentUserResolver;

  public UserController(
      GetProfile getProfile,
      UpdateProfile updateProfile,
      ChangePassword changePassword,
      CurrentUserResolver currentUserResolver) {
    this.getProfile = getProfile;
    this.updateProfile = updateProfile;
    this.changePassword = changePassword;
    this.currentUserResolver = currentUserResolver;
  }

  @GetMapping
  public UserResponse getCurrentProfile() {
    UUID userId = currentUserResolver.requireCurrentUserId();
    return UserResponse.from(getProfile.getById(userId));
  }

  @PutMapping
  public UserResponse updateCurrentProfile(@Valid @RequestBody UpdateProfileRequest request) {
    UUID userId = currentUserResolver.requireCurrentUserId();
    User updated = updateProfile.update(new UpdateProfileCommand(userId, request.displayName()));
    return UserResponse.from(updated);
  }

  @PutMapping("/password")
  public ResponseEntity<Void> changeCurrentPassword(
      @Valid @RequestBody ChangePasswordRequest request) {
    UUID userId = currentUserResolver.requireCurrentUserId();
    changePassword.change(
        new ChangePasswordCommand(userId, request.currentPassword(), request.newPassword()));
    return ResponseEntity.noContent().build();
  }
}
