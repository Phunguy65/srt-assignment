package com.srt.todo.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.srt.todo.application.usecase.AuthenticateUser;
import com.srt.todo.application.usecase.RegisterUser;
import com.srt.todo.domain.exception.DuplicateUserException;
import com.srt.todo.domain.exception.InvalidCredentialsException;
import com.srt.todo.domain.model.User;
import com.srt.todo.infrastructure.security.InvalidTokenException;
import com.srt.todo.infrastructure.security.JwtTokenService;
import com.srt.todo.infrastructure.security.JwtTokenService.IssuedToken;
import com.srt.todo.infrastructure.security.SecurityConfig;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class AuthControllerTest {

  private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
  private static final Instant EXPIRES_AT = Instant.parse("2026-01-01T00:15:00Z");

  @Autowired private MockMvc mockMvc;

  @MockitoBean private RegisterUser registerUser;
  @MockitoBean private AuthenticateUser authenticateUser;
  @MockitoBean private JwtTokenService jwtTokenService;
  @MockitoBean private JwtDecoder jwtDecoder;

  @Test
  void registerReturns201WithoutPassword() throws Exception {
    User user = User.restore(USER_ID, "alice@example.com", "alice", "Alice", "hashed");
    when(registerUser.register(any())).thenReturn(user);

    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"email\":\"alice@example.com\",\"username\":\"alice\","
                        + "\"displayName\":\"Alice\",\"password\":\"password123\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.email").value("alice@example.com"))
        .andExpect(jsonPath("$.username").value("alice"))
        .andExpect(jsonPath("$.password").doesNotExist())
        .andExpect(jsonPath("$.passwordHash").doesNotExist());
  }

  @Test
  void registerReturns409OnDuplicate() throws Exception {
    when(registerUser.register(any()))
        .thenThrow(new DuplicateUserException("Email is already registered"));

    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"email\":\"alice@example.com\",\"username\":\"alice\","
                        + "\"displayName\":\"Alice\",\"password\":\"password123\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409));
  }

  @Test
  void registerReturns400OnInvalidBody() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"email\":\"not-an-email\",\"username\":\"\","
                        + "\"displayName\":\"Alice\",\"password\":\"short\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void loginReturns200WithTokenAndSetsRefreshCookie() throws Exception {
    User user = User.restore(USER_ID, "alice@example.com", "alice", "Alice", "hashed");
    when(authenticateUser.authenticate(any())).thenReturn(user);
    when(jwtTokenService.issueAccessToken(USER_ID))
        .thenReturn(new IssuedToken("access-token", EXPIRES_AT));
    when(jwtTokenService.issueRefreshToken(USER_ID))
        .thenReturn(new IssuedToken("refresh-token", EXPIRES_AT));
    when(jwtTokenService.refreshTokenTtlSeconds()).thenReturn(604800L);

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"identifier\":\"alice\",\"password\":\"password123\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").value("access-token"))
        .andExpect(jsonPath("$.tokenType").value("Bearer"))
        .andExpect(cookie().exists(RefreshTokenCookie.NAME))
        .andExpect(cookie().httpOnly(RefreshTokenCookie.NAME, true))
        .andExpect(
            header().string("Set-Cookie", org.hamcrest.Matchers.containsString("refresh-token")));
  }

  @Test
  void loginReturns401OnBadCredentials() throws Exception {
    when(authenticateUser.authenticate(any())).thenThrow(new InvalidCredentialsException());

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"identifier\":\"alice\",\"password\":\"wrong\"}"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  void refreshReturns401WhenCookieMissing() throws Exception {
    mockMvc.perform(post("/api/auth/refresh")).andExpect(status().isUnauthorized());
  }

  @Test
  void refreshReturns200WithNewAccessToken() throws Exception {
    when(jwtTokenService.parseRefreshToken("refresh-token")).thenReturn(USER_ID);
    when(jwtTokenService.issueAccessToken(USER_ID))
        .thenReturn(new IssuedToken("new-access-token", EXPIRES_AT));

    mockMvc
        .perform(
            post("/api/auth/refresh")
                .cookie(new jakarta.servlet.http.Cookie(RefreshTokenCookie.NAME, "refresh-token")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").value("new-access-token"));
  }

  @Test
  void refreshReturns401OnInvalidToken() throws Exception {
    when(jwtTokenService.parseRefreshToken("bad-token"))
        .thenThrow(new InvalidTokenException("invalid"));

    mockMvc
        .perform(
            post("/api/auth/refresh")
                .cookie(new jakarta.servlet.http.Cookie(RefreshTokenCookie.NAME, "bad-token")))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void refreshReturns401WhenSubjectIsNotUuid() throws Exception {
    when(jwtTokenService.parseRefreshToken("non-uuid-subject-token"))
        .thenThrow(new InvalidTokenException("Token subject is not a valid user id"));

    mockMvc
        .perform(
            post("/api/auth/refresh")
                .cookie(
                    new jakarta.servlet.http.Cookie(
                        RefreshTokenCookie.NAME, "non-uuid-subject-token")))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  void logoutReturns204AndClearsCookie() throws Exception {
    mockMvc
        .perform(post("/api/auth/logout"))
        .andExpect(status().isNoContent())
        .andExpect(cookie().maxAge(RefreshTokenCookie.NAME, 0));
  }
}
