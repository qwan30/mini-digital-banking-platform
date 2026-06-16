package com.minibank.application.user;

/**
 * Authentication use cases for registration, login, refresh, and logout.
 */
public interface AuthService {

    /**
     * Register a new user.
     *
     * @param command registration payload (email, password, fullName)
     * @return public projection of the created user
     * @throws com.minibank.domain.shared.error.ConflictException if {@code email} already exists
     */
    UserResponse register(RegisterUserRequest command);

    /**
     * Authenticate a user with email and password.
     *
     * @param command login payload (email, password)
     * @return bearer token response for valid credentials
     * @throws com.minibank.domain.shared.error.BusinessRuleException if credentials are invalid
     */
    TokenResponse login(LoginRequest command);

    /**
     * Refresh access and refresh tokens using a valid refresh token.
     *
     * @param request refresh payload containing the refresh token
     * @return new bearer token response
     */
    TokenResponse refresh(RefreshRequest request);

    /**
     * Revoke the provided refresh token and invalidate the session.
     *
     * @param request logout payload containing the refresh token to revoke
     */
    void logout(LogoutRequest request);
}
