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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Default {@link AuthService} implementation.
 *
 * <p>Hashes the password with the configured {@link PasswordEncoder} (BCrypt cost 10)
 * before persisting and rejects duplicate emails with HTTP 409 / {@code DUPLICATE_EMAIL}
 * per API Contract §2.1.</p>
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final long ACCESS_TOKEN_EXPIRY_SECONDS = 3600;
    private static final String DEFAULT_ROLE = "USER";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuditService auditService;

    /**
     * Create the authentication service with persistence, password, and token dependencies.
     *
     * @param users user repository port
     * @param passwordEncoder password hash verifier and encoder
     * @param jwtProvider JWT access token provider
     * @param refreshTokenRepository refresh token repository port
     */
    public AuthServiceImpl(
        UserRepository users,
        PasswordEncoder passwordEncoder,
        JwtProvider jwtProvider,
        RefreshTokenRepository refreshTokenRepository,
        AuditService auditService
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.auditService = auditService;
    }

    /**
     * Register a new user with a normalized unique email and hashed password.
     *
     * @param command validated registration command
     * @return public user projection without password fields
     * @throws ConflictException if the normalized email already exists
     */
    @Override
    @Transactional
    public UserResponse register(RegisterUserRequest command) {
        String email = command.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            log.info("register rejected: duplicate email");
            throw new ConflictException(ErrorCode.DUPLICATE_EMAIL, "Email already registered");
        }
        String hash = passwordEncoder.encode(command.password());
        User created = users.save(User.newUser(UUID.randomUUID(), email, hash, command.fullName()));
        auditService.logAuthEvent(created.id(), AuditAction.REGISTER,
            AuditResult.SUCCESS, null, "Registration completed");
        log.info("user registered userId={}", created.id());
        return new UserResponse(created.id(), created.email(), created.fullName(), created.createdAt());
    }

    /**
     * Authenticate a user and issue a bearer JWT for valid credentials.
     *
     * @param command validated login command
     * @return bearer token response
     * @throws BusinessRuleException if the email does not exist or the password is invalid
     */
    @Override
    @Transactional
    public TokenResponse login(LoginRequest command) {
        String email = command.email().trim().toLowerCase();
        User user = users.findByEmail(email)
            .filter(found -> passwordEncoder.matches(command.password(), found.passwordHash()))
            .orElseThrow(() -> {
                auditService.logSecurityFailure(email, "auth", AuditAction.AUTH_FAILURE,
                    null, "Invalid email or password");
                return invalidCredentials();
            });
        String token = jwtProvider.issueToken(user.id(), DEFAULT_ROLE);
        RefreshToken refreshToken = refreshTokenRepository.save(RefreshToken.create(user.id()));
        auditService.logAuthEvent(user.id(), AuditAction.LOGIN,
            AuditResult.SUCCESS, null, "Login completed");
        log.info("user logged in userId={}", user.id());
        return tokenResponse(token, refreshToken.token());
    }

    @Override
    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        RefreshToken existing = findValidRefreshToken(request.refreshToken());
        refreshTokenRepository.save(existing.revoke());
        RefreshToken replacement = refreshTokenRepository.save(RefreshToken.create(existing.userId()));
        String token = jwtProvider.issueToken(existing.userId(), DEFAULT_ROLE);
        auditService.logAuthEvent(existing.userId(), AuditAction.REFRESH,
            AuditResult.SUCCESS, null, "Refresh token rotated");
        log.info("refresh token rotated userId={}", existing.userId());
        return tokenResponse(token, replacement.token());
    }

    @Override
    @Transactional
    public void logout(LogoutRequest request) {
        RefreshToken existing = findValidRefreshToken(request.refreshToken());
        refreshTokenRepository.save(existing.revoke());
        auditService.logAuthEvent(existing.userId(), AuditAction.LOGOUT,
            AuditResult.SUCCESS, null, "Logout completed");
        log.info("refresh token revoked userId={}", existing.userId());
    }

    private BusinessRuleException invalidCredentials() {
        log.warn("login rejected: invalid credentials");
        return new BusinessRuleException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password");
    }

    private RefreshToken findValidRefreshToken(String token) {
        String normalized = token == null ? "" : token.trim();
        if (normalized.isBlank()) {
            throw invalidRefreshToken();
        }
        RefreshToken existing = refreshTokenRepository.findByToken(normalized)
            .orElseThrow(this::invalidRefreshToken);
        if (!existing.isValid()) {
            throw invalidRefreshToken();
        }
        return existing;
    }

    private BusinessRuleException invalidRefreshToken() {
        auditService.logSecurityFailure("anonymous", "auth", AuditAction.AUTH_FAILURE,
            null, "Invalid refresh token");
        log.warn("refresh token rejected");
        return new BusinessRuleException(ErrorCode.UNAUTHORIZED, "Invalid refresh token");
    }

    private TokenResponse tokenResponse(String accessToken, String refreshToken) {
        return new TokenResponse(accessToken, "Bearer", ACCESS_TOKEN_EXPIRY_SECONDS, refreshToken);
    }
}
