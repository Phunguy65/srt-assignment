package com.srt.todo.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.srt.todo.infrastructure.security.JwtTokenService.IssuedToken;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JwtTokenServiceTest {

  private static final Instant FIXED_NOW = Instant.parse("2026-01-01T00:00:00Z");
  private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

  private static SecretKey signingKey() {
    byte[] secret =
        "test-secret-key-for-hs256-signing-must-be-at-least-256-bits-long"
            .getBytes(StandardCharsets.UTF_8);
    return new SecretKeySpec(secret, "HmacSHA256");
  }

  private static JwtProperties properties() {
    return new JwtProperties("unused", Duration.ofMinutes(15), Duration.ofDays(7));
  }

  private static JwtTokenService service(Clock clock) {
    return new JwtTokenService(signingKey(), clock, properties());
  }

  @Test
  void refreshTokenRoundTripsToSubjectUserId() {
    JwtTokenService service = service(Clock.fixed(FIXED_NOW, ZoneOffset.UTC));

    IssuedToken refresh = service.issueRefreshToken(USER_ID);

    assertThat(service.parseRefreshToken(refresh.value())).isEqualTo(USER_ID);
    assertThat(refresh.expiresAt()).isEqualTo(FIXED_NOW.plus(Duration.ofDays(7)));
  }

  @Test
  void accessTokenIsNotAcceptedAsRefreshToken() {
    JwtTokenService service = service(Clock.fixed(FIXED_NOW, ZoneOffset.UTC));

    IssuedToken access = service.issueAccessToken(USER_ID);

    assertThatThrownBy(() -> service.parseRefreshToken(access.value()))
        .isInstanceOf(InvalidTokenException.class);
    assertThat(access.expiresAt()).isEqualTo(FIXED_NOW.plus(Duration.ofMinutes(15)));
  }

  @Test
  void expiredRefreshTokenIsRejected() {
    JwtTokenService issuer = service(Clock.fixed(FIXED_NOW, ZoneOffset.UTC));
    IssuedToken refresh = issuer.issueRefreshToken(USER_ID);

    JwtTokenService laterValidator =
        service(Clock.fixed(FIXED_NOW.plus(Duration.ofDays(8)), ZoneOffset.UTC));

    assertThatThrownBy(() -> laterValidator.parseRefreshToken(refresh.value()))
        .isInstanceOf(InvalidTokenException.class);
  }

  @Test
  void malformedTokenIsRejected() {
    JwtTokenService service = service(Clock.fixed(FIXED_NOW, ZoneOffset.UTC));

    assertThatThrownBy(() -> service.parseRefreshToken("not-a-jwt"))
        .isInstanceOf(InvalidTokenException.class);
  }

  @Test
  void refreshTokenWithNonUuidSubjectIsRejected() {
    Clock clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
    JwtTokenService service = service(clock);
    String token =
        signedRefreshToken(clock, "not-a-uuid", FIXED_NOW, FIXED_NOW.plus(Duration.ofDays(7)));

    assertThatThrownBy(() -> service.parseRefreshToken(token))
        .isInstanceOf(InvalidTokenException.class);
  }

  private static String signedRefreshToken(
      Clock clock, String subject, Instant issuedAt, Instant expiresAt) {
    JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(signingKey()));
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .subject(subject)
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .claim("type", "refresh")
            .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }

  @Test
  void ttlSecondsReflectConfiguration() {
    JwtTokenService service = service(Clock.fixed(FIXED_NOW, ZoneOffset.UTC));

    assertThat(service.accessTokenTtlSeconds()).isEqualTo(Duration.ofMinutes(15).toSeconds());
    assertThat(service.refreshTokenTtlSeconds()).isEqualTo(Duration.ofDays(7).toSeconds());
  }
}
