package com.srt.todo.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request payload for updating the authenticated user's display name. */
public record UpdateProfileRequest(
    @NotBlank(message = "Display name must not be blank")
        @Size(max = 100, message = "Display name must not exceed 100 characters")
        String displayName) {}
