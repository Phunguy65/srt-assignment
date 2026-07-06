package com.srt.todo.infrastructure.web.dto;

import java.time.Instant;

/** Response carrying a freshly issued access token and its expiry, returned by token refresh. */
public record RefreshResponse(String accessToken, String tokenType, Instant expiresAt) {

  public static RefreshResponse bearer(String accessToken, Instant expiresAt) {
    return new RefreshResponse(accessToken, "Bearer", expiresAt);
  }
}
