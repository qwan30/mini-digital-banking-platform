package com.minibank.application.user;

/**
 * Authentication use cases — registration today, login next.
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
}
