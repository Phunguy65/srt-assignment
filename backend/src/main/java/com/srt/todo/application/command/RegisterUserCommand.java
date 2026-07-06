package com.srt.todo.application.command;

/**
 * Input for registering a new user. Presence and format are validated by the web and domain layers.
 */
public record RegisterUserCommand(
    String email, String username, String displayName, String password) {}
