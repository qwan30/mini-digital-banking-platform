package com.minibank.application.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

/**
 * Issues and parses HS256 JWT access tokens for authenticated Mini Bank users.
 */
@Component
public class JwtProvider {

    private static final String ROLE_CLAIM = "role";

    private final SecretKey signingKey;
    private final long expirySeconds;
    private final Clock clock;

    /**
     * Create the provider from application configuration.
     *
     * @param secret base64-encoded HS256 secret with at least 256 bits after decoding
     * @param expirySeconds token lifetime in seconds
     */
    @Autowired
    public JwtProvider(@Value("${app.jwt.secret}") String secret,
                       @Value("${app.jwt.expiry-seconds:3600}") long expirySeconds) {
        this(secret, expirySeconds, Clock.systemUTC());
    }

    JwtProvider(String secret, long expirySeconds, Clock clock) {
        if (expirySeconds <= 0) {
            throw new IllegalArgumentException("expirySeconds must be positive");
        }
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(requireText(secret, "secret")));
        this.expirySeconds = expirySeconds;
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Issue a signed access token for a user.
     *
     * @param userId authenticated user's UUID used as the JWT subject
     * @param role role claim to include in the token
     * @return compact serialized JWT
     */
    public String issueToken(UUID userId, String role) {
        Objects.requireNonNull(userId, "userId");
        String normalizedRole = requireText(role, "role");
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plusSeconds(expirySeconds);
        return Jwts.builder()
            .subject(userId.toString())
            .claim(ROLE_CLAIM, normalizedRole)
            .issuedAt(Date.from(issuedAt))
            .expiration(Date.from(expiresAt))
            .signWith(signingKey)
            .compact();
    }

    /**
     * Parse and validate a signed access token.
     *
     * @param token compact serialized JWT
     * @return parsed claims containing user id, role, issued-at, and expiration instants
     * @throws io.jsonwebtoken.JwtException if the token is malformed, expired, or signed by another key
     * @throws IllegalArgumentException if required claims are missing or invalid
     */
    public JwtClaims parseToken(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(signingKey)
            .clock(() -> Date.from(clock.instant()))
            .build()
            .parseSignedClaims(requireText(token, "token"))
            .getPayload();
        return new JwtClaims(
            UUID.fromString(requireText(claims.getSubject(), "subject")),
            requireText(claims.get(ROLE_CLAIM, String.class), ROLE_CLAIM),
            requireDate(claims.getIssuedAt(), "issuedAt").toInstant(),
            requireDate(claims.getExpiration(), "expiration").toInstant());
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    private static Date requireDate(Date value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " must not be missing");
        }
        return value;
    }

    /**
     * Public projection of JWT claims used by authentication and authorization code.
     *
     * @param userId user UUID from the JWT subject
     * @param role role claim from the token
     * @param issuedAt token issue instant
     * @param expiresAt token expiration instant
     */
    public record JwtClaims(UUID userId, String role, Instant issuedAt, Instant expiresAt) {
    }
}
