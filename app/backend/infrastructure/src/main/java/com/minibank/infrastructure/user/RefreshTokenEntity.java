package com.minibank.infrastructure.user;

import com.minibank.domain.user.RefreshToken;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA persistence entity for rotating refresh tokens.
 */
@Entity
@Table(name = "refresh_tokens")
public class RefreshTokenEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "token", nullable = false, unique = true, length = 128)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected RefreshTokenEntity() {
        // required by JPA
    }

    private RefreshTokenEntity(UUID id, UUID userId, String token, Instant expiresAt,
                               boolean revoked, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.token = token;
        this.expiresAt = expiresAt;
        this.revoked = revoked;
        this.createdAt = createdAt;
    }

    public static RefreshTokenEntity fromDomain(RefreshToken refreshToken) {
        return new RefreshTokenEntity(refreshToken.id(), refreshToken.userId(), refreshToken.token(),
            refreshToken.expiresAt(), refreshToken.revoked(), refreshToken.createdAt());
    }

    public RefreshToken toDomain() {
        return new RefreshToken(id, userId, token, expiresAt, revoked, createdAt);
    }
}
