package com.srt.todo.infrastructure.security;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Resolves the authenticated user's id from the JWT {@code sub} claim, keeping Spring Security
 * types out of controllers. Controllers pass the resulting plain UUID into commands and queries.
 */
@Component
public class CurrentUserResolver {

  /**
   * Returns the authenticated user's id.
   *
   * @throws InvalidTokenException when there is no authenticated JWT principal or the subject is
   *     not a valid UUID
   */
  public UUID requireCurrentUserId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
      throw new InvalidTokenException("No authenticated user in the security context");
    }
    try {
      return UUID.fromString(jwt.getSubject());
    } catch (IllegalArgumentException ex) {
      throw new InvalidTokenException("Token subject is not a valid user id");
    }
  }
}
