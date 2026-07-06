package com.srt.todo.infrastructure.web;

import org.springframework.http.ResponseCookie;

/**
 * Builds refresh-token cookies as HttpOnly, SameSite=Strict, and scoped to {@code /api/auth}. The
 * Secure flag mirrors whether the request arrived over HTTPS so local HTTP development still works.
 */
public final class RefreshTokenCookie {

  public static final String NAME = "refresh_token";
  private static final String PATH = "/api/auth";

  private RefreshTokenCookie() {}

  /** Creates a cookie carrying the refresh token, expiring after the given seconds. */
  public static ResponseCookie create(String token, long maxAgeSeconds, boolean secure) {
    return base(token, secure).maxAge(maxAgeSeconds).build();
  }

  /** Creates an already-expired cookie that clears the refresh token on the client. */
  public static ResponseCookie expired(boolean secure) {
    return base("", secure).maxAge(0).build();
  }

  private static ResponseCookie.ResponseCookieBuilder base(String value, boolean secure) {
    return ResponseCookie.from(NAME, value)
        .httpOnly(true)
        .secure(secure)
        .sameSite("Strict")
        .path(PATH);
  }
}
