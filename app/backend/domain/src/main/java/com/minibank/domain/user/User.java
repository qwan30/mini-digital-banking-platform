package com.minibank.domain.user;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Pure-domain {@code User} aggregate root.
 *
 * <p>Persisted via the {@code UserRepository} port; no JPA / framework annotations live in
 * this class so the domain module stays free of infrastructure concerns.</p>
 *
 * @param id           UUID primary key
 * @param email        unique login identifier; must be non-blank
 * @param passwordHash bcrypt hash of the password (never the plaintext)
 * @param fullName     display name (optional)
 * @param status       lifecycle status — {@code ACTIVE} or {@code SUSPENDED}
 * @param createdAt    UTC instant the user was registered
 * @param updatedAt    UTC instant of the last mutation
 */
public record User(
    UUID id,
    String email,
    String passwordHash,
    String fullName,
    UserStatus status,
    Instant createdAt,
    Instant updatedAt
) {

    public User {
        Objects.requireNonNull(id, "id");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("passwordHash must not be blank");
        }
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /** Create a fresh ACTIVE user; timestamps default to {@code now}. */
    public static User newUser(UUID id, String email, String passwordHash, String fullName) {
        Instant now = Instant.now();
        return new User(id, email, passwordHash, fullName, UserStatus.ACTIVE, now, now);
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}
