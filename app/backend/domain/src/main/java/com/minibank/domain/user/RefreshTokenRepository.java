package com.minibank.domain.user;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for refresh token persistence.
 */
public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken token);

    Optional<RefreshToken> findByToken(String token);

    /** Revoke all active tokens for the given user (used on logout). */
    void revokeAllByUserId(UUID userId);
}
