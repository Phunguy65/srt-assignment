package com.srt.todo.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

/** Request payload for logging in with an identifier matching either email or username. */
public record LoginRequest(
    @NotBlank(message = "Identifier must not be blank") String identifier,
    @NotBlank(message = "Password must not be blank") String password) {}
