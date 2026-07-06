package com.srt.todo.infrastructure.web;

import com.srt.todo.application.command.AuthenticateUserCommand;
import com.srt.todo.application.command.RegisterUserCommand;
import com.srt.todo.application.usecase.AuthenticateUser;
import com.srt.todo.application.usecase.RegisterUser;
import com.srt.todo.domain.model.User;
import com.srt.todo.infrastructure.security.JwtTokenService;
import com.srt.todo.infrastructure.security.JwtTokenService.IssuedToken;
import com.srt.todo.infrastructure.web.dto.LoginRequest;
import com.srt.todo.infrastructure.web.dto.RefreshResponse;
import com.srt.todo.infrastructure.web.dto.RegisterRequest;
import com.srt.todo.infrastructure.web.dto.TokenResponse;
import com.srt.todo.infrastructure.web.dto.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for authentication under /api/auth. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final RegisterUser registerUser;
  private final AuthenticateUser authenticateUser;
  private final JwtTokenService jwtTokenService;

  public AuthController(
      RegisterUser registerUser,
      AuthenticateUser authenticateUser,
      JwtTokenService jwtTokenService) {
    this.registerUser = registerUser;
    this.authenticateUser = authenticateUser;
    this.jwtTokenService = jwtTokenService;
  }

  @PostMapping("/register")
  public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
    User user =
        registerUser.register(
            new RegisterUserCommand(
                request.email(), request.username(), request.displayName(), request.password()));
    return ResponseEntity.created(URI.create("/api/users/" + user.getId()))
        .body(UserResponse.from(user));
  }

  @PostMapping("/login")
  public ResponseEntity<TokenResponse> login(
      @Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
    User user =
        authenticateUser.authenticate(
            new AuthenticateUserCommand(request.identifier(), request.password()));
    IssuedToken accessToken = jwtTokenService.issueAccessToken(user.getId());
    IssuedToken refreshToken = jwtTokenService.issueRefreshToken(user.getId());
    ResponseCookie cookie =
        RefreshTokenCookie.create(
            refreshToken.value(), jwtTokenService.refreshTokenTtlSeconds(), httpRequest.isSecure());
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.toString())
        .body(TokenResponse.bearer(accessToken.value(), accessToken.expiresAt()));
  }

  @PostMapping("/refresh")
  public ResponseEntity<RefreshResponse> refresh(
      @CookieValue(name = RefreshTokenCookie.NAME, required = false) String refreshToken) {
    if (refreshToken == null || refreshToken.isBlank()) {
      return ResponseEntity.status(401).build();
    }
    UUID userId = jwtTokenService.parseRefreshToken(refreshToken);
    IssuedToken accessToken = jwtTokenService.issueAccessToken(userId);
    return ResponseEntity.ok(RefreshResponse.bearer(accessToken.value(), accessToken.expiresAt()));
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
    ResponseCookie cookie = RefreshTokenCookie.expired(httpRequest.isSecure());
    return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
  }
}
