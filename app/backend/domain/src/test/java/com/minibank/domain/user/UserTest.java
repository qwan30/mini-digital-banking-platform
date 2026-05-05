package com.minibank.domain.user;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    void newUserDefaultsActiveAndStampsTimestamps() {
        User u = User.newUser(UUID.randomUUID(), "alice@example.com", "$2a$hash", "Alice");
        assertThat(u.status()).isEqualTo(UserStatus.ACTIVE);
        assertThat(u.isActive()).isTrue();
        assertThat(u.createdAt()).isNotNull();
        assertThat(u.updatedAt()).isEqualTo(u.createdAt());
    }

    @Test
    void rejectsBlankEmail() {
        assertThatThrownBy(() ->
            new User(UUID.randomUUID(), "", "h", "n", UserStatus.ACTIVE, Instant.now(), Instant.now()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("email");
    }

    @Test
    void rejectsBlankPasswordHash() {
        assertThatThrownBy(() ->
            new User(UUID.randomUUID(), "a@b.c", "", "n", UserStatus.ACTIVE, Instant.now(), Instant.now()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("passwordHash");
    }

    @Test
    void rejectsNullStatus() {
        assertThatThrownBy(() ->
            new User(UUID.randomUUID(), "a@b.c", "h", "n", null, Instant.now(), Instant.now()))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void suspendedUserIsNotActive() {
        Instant now = Instant.now();
        User u = new User(UUID.randomUUID(), "a@b.c", "h", "n", UserStatus.SUSPENDED, now, now);
        assertThat(u.isActive()).isFalse();
    }
}
