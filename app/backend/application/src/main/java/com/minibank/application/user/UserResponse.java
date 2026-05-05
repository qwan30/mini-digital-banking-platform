package com.minibank.application.user;

import java.time.Instant;
import java.util.UUID;

/**
 * Public projection of a {@code User} returned to API callers.
 * Password hash is intentionally excluded.
 */
public record UserResponse(UUID userId, String email, String fullName, Instant createdAt) {
}
