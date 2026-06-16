package com.minibank.domain.user;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Domain tests for {@link RefreshToken} — Wave 3.1.
 */
class RefreshTokenTest {

    @Test
    void create_generatesValidToken() {
        UUID userId = UUID.randomUUID();
        RefreshToken token = RefreshToken.create(userId);

        assertThat(token.id()).isNotNull();
        assertThat(token.userId()).isEqualTo(userId);
        assertThat(token.token()).isNotNull().isNotBlank();
        assertThat(token.expiresAt()).isAfter(Instant.now());
        assertThat(token.revoked()).isFalse();
        assertThat(token.createdAt()).isNotNull();
    }

    @Test
    void isValid_returnsTrueForFreshToken() {
        RefreshToken token = RefreshToken.create(UUID.randomUUID());
        assertThat(token.isValid()).isTrue();
    }

    @Test
    void isValid_returnsFalseForRevokedToken() {
        RefreshToken token = RefreshToken.create(UUID.randomUUID()).revoke();
        assertThat(token.isValid()).isFalse();
    }

    @Test
    void isValid_returnsFalseForExpiredToken() {
        UUID userId = UUID.randomUUID();
        RefreshToken expired = new RefreshToken(
            UUID.randomUUID(), userId, "expired-token",
            Instant.now().minusSeconds(60), false, Instant.now().minusSeconds(1900));

        assertThat(expired.isValid()).isFalse();
    }

    @Test
    void revoke_returnsNewTokenWithRevokedTrue() {
        RefreshToken original = RefreshToken.create(UUID.randomUUID());
        RefreshToken revoked = original.revoke();

        assertThat(revoked.revoked()).isTrue();
        assertThat(revoked.id()).isEqualTo(original.id());
        assertThat(revoked.token()).isEqualTo(original.token());
        // Original is unchanged (immutable)
        assertThat(original.revoked()).isFalse();
    }

    @Test
    void constructor_rejectsNullUserId() {
        assertThatThrownBy(() -> RefreshToken.create(null))
            .isInstanceOf(NullPointerException.class);
    }
}
