package com.srt.todo.application.command;

import java.util.UUID;

/** Input for changing a user's password given the current and new passwords. */
public record ChangePasswordCommand(UUID userId, String currentPassword, String newPassword) {}
