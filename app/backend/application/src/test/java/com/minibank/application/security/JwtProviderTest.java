package com.minibank.application.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtProviderTest {

    private static final Instant NOW = Instant.parse("2026-05-01T10:00:00Z");
    private static final String SECRET = base64Secret("0123456789abcdef0123456789abcdef");
    private static final String OTHER_SECRET = base64Secret("abcdef0123456789abcdef0123456789");

    @Test
    void issueTokenIncludesSubjectRoleIssuedAtAndExpiry() {
        UUID userId = UUID.randomUUID();
        JwtProvider provider = new JwtProvider(SECRET, 3600, fixedClock(NOW));

        String token = provider.issueToken(userId, "CUSTOMER");
        JwtProvider.JwtClaims claims = provider.parseToken(token);

        assertThat(claims.userId()).isEqualTo(userId);
        assertThat(claims.role()).isEqualTo("CUSTOMER");
        assertThat(claims.issuedAt()).isEqualTo(NOW);
        assertThat(claims.expiresAt()).isEqualTo(NOW.plusSeconds(3600));
    }

    @Test
    void parseTokenRejectsInvalidSignature() {
        UUID userId = UUID.randomUUID();
        String token = new JwtProvider(SECRET, 3600, fixedClock(NOW)).issueToken(userId, "CUSTOMER");
        JwtProvider providerWithDifferentSecret = new JwtProvider(OTHER_SECRET, 3600, fixedClock(NOW));

        assertThatThrownBy(() -> providerWithDifferentSecret.parseToken(token))
            .isInstanceOf(SignatureException.class);
    }

    @Test
    void parseTokenRejectsExpiredToken() {
        UUID userId = UUID.randomUUID();
        String token = new JwtProvider(SECRET, 1, fixedClock(NOW)).issueToken(userId, "CUSTOMER");
        JwtProvider providerAfterExpiry = new JwtProvider(SECRET, 1, fixedClock(NOW.plusSeconds(2)));

        assertThatThrownBy(() -> providerAfterExpiry.parseToken(token))
            .isInstanceOf(ExpiredJwtException.class);
    }

    private static Clock fixedClock(Instant instant) {
        return Clock.fixed(instant, ZoneOffset.UTC);
    }

    private static String base64Secret(String secret) {
        return Base64.getEncoder().encodeToString(secret.getBytes(StandardCharsets.UTF_8));
    }
}
