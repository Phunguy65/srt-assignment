package com.srt.todo.application.command;

/** Input for authenticating a user by an identifier matching either email or username. */
public record AuthenticateUserCommand(String identifier, String password) {}
