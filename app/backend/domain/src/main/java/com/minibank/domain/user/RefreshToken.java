package com.minibank.domain.user;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable refresh token used to obtain new JWT access tokens
 * without re-authenticating with credentials.
 *
 * @param id         unique token ID
 * @param userId     the user this token belongs to
 * @param token      opaque token value (UUID string)
 * @param expiresAt  UTC instant when this token expires
 * @param revoked    whether this token has been revoked (e.g., by logout)
 * @param createdAt  UTC instant when this token was created
 */
public record RefreshToken(
    UUID id,
    UUID userId,
    String token,
    Instant expiresAt,
    boolean revoked,
    Instant createdAt
) {

    public RefreshToken {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(userId, "userId");
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(expiresAt, "expiresAt");
        Objects.requireNonNull(createdAt, "createdAt");
    }

    /** Default refresh token lifetime: 30 minutes. */
    private static final long DEFAULT_TTL_SECONDS = 1800;

    /**
     * Create a new refresh token for the given user.
     *
     * @param userId the owning user
     * @return fresh, non-revoked refresh token
     */
    public static RefreshToken create(UUID userId) {
        Instant now = Instant.now();
        return new RefreshToken(
            UUID.randomUUID(),
            userId,
            UUID.randomUUID().toString(),
            now.plusSeconds(DEFAULT_TTL_SECONDS),
            false,
            now
        );
    }

    /** Whether this token is still valid (not expired and not revoked). */
    public boolean isValid() {
        return !revoked && Instant.now().isBefore(expiresAt);
    }

    /** Revoke this token — returns a new record with revoked=true. */
    public RefreshToken revoke() {
        return new RefreshToken(id, userId, token, expiresAt, true, createdAt);
    }
}
