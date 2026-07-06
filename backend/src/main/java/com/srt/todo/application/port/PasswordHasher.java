package com.srt.todo.application.port;

/**
 * Application port for password hashing and verification. Keeps interactors free of any security
 * framework; an infrastructure adapter provides the concrete algorithm.
 */
public interface PasswordHasher {

  String hash(String rawPassword);

  boolean matches(String rawPassword, String passwordHash);
}
