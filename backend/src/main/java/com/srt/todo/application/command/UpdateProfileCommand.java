package com.srt.todo.application.command;

import java.util.UUID;

/** Input for updating a user's display name. */
public record UpdateProfileCommand(UUID userId, String displayName) {}
