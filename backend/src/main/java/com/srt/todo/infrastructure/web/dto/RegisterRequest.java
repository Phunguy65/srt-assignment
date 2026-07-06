package com.srt.todo.infrastructure.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request payload for registering a new user. */
public record RegisterRequest(
    @NotBlank(message = "Email must not be blank")
        @Email(message = "Email must be a valid address")
        @Size(max = 254, message = "Email must not exceed 254 characters")
        String email,
    @NotBlank(message = "Username must not be blank")
        @Size(max = 50, message = "Username must not exceed 50 characters")
        String username,
    @NotBlank(message = "Display name must not be blank")
        @Size(max = 100, message = "Display name must not exceed 100 characters")
        String displayName,
    @NotBlank(message = "Password must not be blank")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password) {}
