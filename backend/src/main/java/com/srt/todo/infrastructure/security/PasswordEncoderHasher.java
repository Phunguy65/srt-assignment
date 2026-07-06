package com.srt.todo.infrastructure.security;

import com.srt.todo.application.port.PasswordHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Infrastructure adapter implementing the application {@link PasswordHasher} port with a Spring
 * Security {@link PasswordEncoder} (BCrypt), keeping the security framework out of the application
 * layer.
 */
@Component
public class PasswordEncoderHasher implements PasswordHasher {

  private final PasswordEncoder passwordEncoder;

  public PasswordEncoderHasher(PasswordEncoder passwordEncoder) {
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public String hash(String rawPassword) {
    return passwordEncoder.encode(rawPassword);
  }

  @Override
  public boolean matches(String rawPassword, String passwordHash) {
    return passwordEncoder.matches(rawPassword, passwordHash);
  }
}
