package com.minibank.application.user;

import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserServiceImpl}.
 */
class UserServiceImplTest {

    private final UserRepository users = mock(UserRepository.class);
    private final UserServiceImpl service = new UserServiceImpl(users);

    @Test
    void getProfileReturnsProjectionWithoutPassword() {
        UUID id = UUID.randomUUID();
        User user = User.newUser(id, "alice@example.com", "$2a$10$hash", "Alice");
        when(users.findById(id)).thenReturn(Optional.of(user));

        UserResponse result = service.getProfile(id);

        assertThat(result.userId()).isEqualTo(id);
        assertThat(result.email()).isEqualTo("alice@example.com");
        assertThat(result.fullName()).isEqualTo("Alice");
        assertThat(result.createdAt()).isNotNull();
    }

    @Test
    void getProfileThrowsNotFoundForMissingUser() {
        UUID id = UUID.randomUUID();
        when(users.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getProfile(id))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("User not found");
    }
}
