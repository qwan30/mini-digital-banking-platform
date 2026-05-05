package com.minibank.application.user;

import com.minibank.domain.shared.error.ConflictException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import com.minibank.domain.user.UserStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock UserRepository users;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks AuthServiceImpl service;

    @Test
    void registerHashesPasswordAndPersistsUser() {
        when(users.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("$2a$10$hash");
        when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse resp = service.register(new RegisterUserRequest(
            "alice@example.com", "Secret123", "Alice"));

        assertThat(resp.email()).isEqualTo("alice@example.com");
        assertThat(resp.fullName()).isEqualTo("Alice");
        assertThat(resp.userId()).isNotNull();
        verify(passwordEncoder).encode("Secret123");
    }

    @Test
    void registerLowercasesEmailBeforeStoring() {
        when(users.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$hash");
        when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse resp = service.register(new RegisterUserRequest(
            "  Alice@Example.COM  ", "Secret123", "Alice"));

        assertThat(resp.email()).isEqualTo("alice@example.com");
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(users.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterUserRequest(
            "alice@example.com", "Secret123", "Alice")))
            .isInstanceOf(ConflictException.class)
            .matches(e -> ((ConflictException) e).errorCode() == ErrorCode.DUPLICATE_EMAIL);

        verify(users, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void registerNeverReturnsPasswordHash() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        when(users.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$hash");
        when(users.save(any(User.class))).thenReturn(
            new User(id, "a@b.c", "$2a$10$hash", "A", UserStatus.ACTIVE, now, now));

        UserResponse resp = service.register(new RegisterUserRequest("a@b.c", "Secret123", "A"));

        // UserResponse record exposes only userId, email, fullName, createdAt — no hash.
        assertThat(resp.toString()).doesNotContain("hash");
        assertThat(resp.toString()).doesNotContain("Secret");
    }
}
