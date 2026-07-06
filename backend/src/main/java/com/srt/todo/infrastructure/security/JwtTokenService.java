package com.srt.todo.infrastructure.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

/**
 * Issues and validates JWTs signed with HMAC HS256. Access and refresh tokens share the signing
 * secret but carry a distinct {@code type} claim so a refresh token cannot be used as an access
 * token. The subject claim carries the user's UUID.
 */
@Service
public class JwtTokenService {

  static final String CLAIM_TYPE = "type";
  static final String TYPE_ACCESS = "access";
  static final String TYPE_REFRESH = "refresh";

  private final JwtEncoder encoder;
  private final JwtDecoder decoder;
  private final Clock clock;
  private final Duration accessTtl;
  private final Duration refreshTtl;

  public JwtTokenService(SecretKey signingKey, Clock clock, JwtProperties properties) {
    this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(signingKey));
    NimbusJwtDecoder nimbusDecoder =
        NimbusJwtDecoder.withSecretKey(signingKey).macAlgorithm(MacAlgorithm.HS256).build();
    JwtTimestampValidator timestampValidator = new JwtTimestampValidator();
    timestampValidator.setClock(clock);
    nimbusDecoder.setJwtValidator(timestampValidator);
    this.decoder = nimbusDecoder;
    this.clock = clock;
    this.accessTtl = properties.accessTtl();
    this.refreshTtl = properties.refreshTtl();
  }

  /** Issues a short-lived access token for the given user id. */
  public IssuedToken issueAccessToken(UUID userId) {
    return issue(userId, TYPE_ACCESS, accessTtl);
  }

  /** Issues a longer-lived refresh token for the given user id. */
  public IssuedToken issueRefreshToken(UUID userId) {
    return issue(userId, TYPE_REFRESH, refreshTtl);
  }

  /**
   * Validates a refresh token's signature, expiry, and type, returning the subject user id.
   *
   * @throws InvalidTokenException when the token is malformed, expired, or not a refresh token
   */
  public UUID parseRefreshToken(String token) {
    Jwt jwt = decode(token);
    if (!TYPE_REFRESH.equals(jwt.getClaimAsString(CLAIM_TYPE))) {
      throw new InvalidTokenException("Token is not a refresh token");
    }
    return parseSubject(jwt.getSubject());
  }

  /** Seconds until the access token expires, for client scheduling. */
  public long accessTokenTtlSeconds() {
    return accessTtl.toSeconds();
  }

  /** Seconds until the refresh token expires, used to scope the cookie lifetime. */
  public long refreshTokenTtlSeconds() {
    return refreshTtl.toSeconds();
  }

  private IssuedToken issue(UUID userId, String type, Duration ttl) {
    Instant now = clock.instant();
    Instant expiresAt = now.plus(ttl);
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .subject(userId.toString())
            .issuedAt(now)
            .expiresAt(expiresAt)
            .claim(CLAIM_TYPE, type)
            .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    String value = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    return new IssuedToken(value, expiresAt);
  }

  private Jwt decode(String token) {
    try {
      return decoder.decode(token);
    } catch (JwtException ex) {
      throw new InvalidTokenException(ex.getMessage());
    }
  }

  private UUID parseSubject(String subject) {
    try {
      return UUID.fromString(subject);
    } catch (IllegalArgumentException ex) {
      throw new InvalidTokenException("Token subject is not a valid user id");
    }
  }

  /** A signed token value plus its expiry instant. */
  public record IssuedToken(String value, Instant expiresAt) {}
}
