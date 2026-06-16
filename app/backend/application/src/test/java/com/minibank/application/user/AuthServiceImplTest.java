package com.minibank.application.user;

import com.minibank.application.audit.AuditService;
import com.minibank.application.security.JwtProvider;
import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditResult;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ConflictException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.user.RefreshToken;
import com.minibank.domain.user.RefreshTokenRepository;
import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import com.minibank.domain.user.UserStatus;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock UserRepository users;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtProvider jwtProvider;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock AuditService auditService;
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
        verify(auditService).logAuthEvent(resp.userId(), AuditAction.REGISTER,
            AuditResult.SUCCESS, null, "Registration completed");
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

    @Test
    void loginValidCredentialsReturnsBearerToken() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        User user = new User(id, "alice@example.com", "$2a$10$hash", "Alice",
            UserStatus.ACTIVE, now, now);
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Secret123", "$2a$10$hash")).thenReturn(true);
        when(jwtProvider.issueToken(id, "USER")).thenReturn("jwt-token");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        TokenResponse resp = service.login(new LoginRequest("  Alice@Example.COM  ", "Secret123"));

        assertThat(resp.accessToken()).isEqualTo("jwt-token");
        assertThat(resp.tokenType()).isEqualTo("Bearer");
        assertThat(resp.expiresIn()).isEqualTo(3600);
        assertThat(resp.refreshToken()).isNotBlank();
        assertThat(resp.refreshToken()).isNotEqualTo("dummy-refresh-token");

        ArgumentCaptor<RefreshToken> saved = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(saved.capture());
        assertThat(saved.getValue().userId()).isEqualTo(id);
        assertThat(saved.getValue().revoked()).isFalse();
        assertThat(saved.getValue().token()).isEqualTo(resp.refreshToken());
        verify(auditService).logAuthEvent(id, AuditAction.LOGIN,
            AuditResult.SUCCESS, null, "Login completed");
    }

    @Test
    void refreshValidTokenRotatesRefreshTokenAndReturnsNewAccessToken() {
        UUID userId = UUID.randomUUID();
        RefreshToken existing = new RefreshToken(UUID.randomUUID(), userId, "old-refresh-token",
            Instant.now().plusSeconds(60), false, Instant.now().minusSeconds(60));
        when(refreshTokenRepository.findByToken("old-refresh-token")).thenReturn(Optional.of(existing));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtProvider.issueToken(userId, "USER")).thenReturn("new-access-token");

        TokenResponse resp = service.refresh(new RefreshRequest("old-refresh-token"));

        assertThat(resp.accessToken()).isEqualTo("new-access-token");
        assertThat(resp.tokenType()).isEqualTo("Bearer");
        assertThat(resp.expiresIn()).isEqualTo(3600);
        assertThat(resp.refreshToken()).isNotBlank();
        assertThat(resp.refreshToken()).isNotEqualTo("old-refresh-token");

        ArgumentCaptor<RefreshToken> saved = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).anySatisfy(token -> {
            assertThat(token.id()).isEqualTo(existing.id());
            assertThat(token.revoked()).isTrue();
        });
        assertThat(saved.getAllValues()).anySatisfy(token -> {
            assertThat(token.userId()).isEqualTo(userId);
            assertThat(token.revoked()).isFalse();
            assertThat(token.token()).isEqualTo(resp.refreshToken());
        });
        verify(auditService).logAuthEvent(userId, AuditAction.REFRESH,
            AuditResult.SUCCESS, null, "Refresh token rotated");
    }

    @Test
    void refreshMissingTokenThrowsUnauthorized() {
        when(refreshTokenRepository.findByToken("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("missing")))
            .isInstanceOf(BusinessRuleException.class)
            .matches(e -> ((BusinessRuleException) e).errorCode() == ErrorCode.UNAUTHORIZED);

        verify(jwtProvider, never()).issueToken(any(), anyString());
        verify(refreshTokenRepository, never()).save(any());
        verify(auditService).logSecurityFailure("anonymous", "auth",
            AuditAction.AUTH_FAILURE, null, "Invalid refresh token");
    }

    @Test
    void refreshRevokedTokenThrowsUnauthorized() {
        UUID userId = UUID.randomUUID();
        RefreshToken revoked = new RefreshToken(UUID.randomUUID(), userId, "revoked-token",
            Instant.now().plusSeconds(60), true, Instant.now().minusSeconds(60));
        when(refreshTokenRepository.findByToken("revoked-token")).thenReturn(Optional.of(revoked));

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("revoked-token")))
            .isInstanceOf(BusinessRuleException.class)
            .matches(e -> ((BusinessRuleException) e).errorCode() == ErrorCode.UNAUTHORIZED);

        verify(jwtProvider, never()).issueToken(any(), anyString());
        verify(refreshTokenRepository, never()).save(any());
        verify(auditService).logSecurityFailure("anonymous", "auth",
            AuditAction.AUTH_FAILURE, null, "Invalid refresh token");
    }

    @Test
    void logoutValidTokenRevokesRefreshToken() {
        UUID userId = UUID.randomUUID();
        RefreshToken existing = new RefreshToken(UUID.randomUUID(), userId, "logout-token",
            Instant.now().plusSeconds(60), false, Instant.now().minusSeconds(60));
        when(refreshTokenRepository.findByToken("logout-token")).thenReturn(Optional.of(existing));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        service.logout(new LogoutRequest("logout-token"));

        ArgumentCaptor<RefreshToken> saved = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(saved.capture());
        assertThat(saved.getValue().id()).isEqualTo(existing.id());
        assertThat(saved.getValue().revoked()).isTrue();
        verify(auditService).logAuthEvent(userId, AuditAction.LOGOUT,
            AuditResult.SUCCESS, null, "Logout completed");
    }

    @Test
    void logoutInvalidTokenThrowsUnauthorized() {
        when(refreshTokenRepository.findByToken("bad-token")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.logout(new LogoutRequest("bad-token")))
            .isInstanceOf(BusinessRuleException.class)
            .matches(e -> ((BusinessRuleException) e).errorCode() == ErrorCode.UNAUTHORIZED);

        verify(refreshTokenRepository, never()).save(any());
        verify(auditService).logSecurityFailure("anonymous", "auth",
            AuditAction.AUTH_FAILURE, null, "Invalid refresh token");
    }

    @Test
    void loginRejectsWrongPasswordWithoutIssuingToken() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        User user = new User(id, "alice@example.com", "$2a$10$hash", "Alice",
            UserStatus.ACTIVE, now, now);
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("bad", "$2a$10$hash")).thenReturn(false);

        assertThatThrownBy(() -> service.login(new LoginRequest("alice@example.com", "bad")))
            .isInstanceOf(BusinessRuleException.class)
            .matches(e -> ((BusinessRuleException) e).errorCode() == ErrorCode.INVALID_CREDENTIALS);

        verify(jwtProvider, never()).issueToken(any(), anyString());
        verify(auditService).logSecurityFailure("alice@example.com", "auth",
            AuditAction.AUTH_FAILURE, null, "Invalid email or password");
    }

    @Test
    void loginRejectsUnknownEmailWithoutIssuingToken() {
        when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("missing@example.com", "Secret123")))
            .isInstanceOf(BusinessRuleException.class)
            .matches(e -> ((BusinessRuleException) e).errorCode() == ErrorCode.INVALID_CREDENTIALS);

        verify(jwtProvider, never()).issueToken(any(), anyString());
    }
}
