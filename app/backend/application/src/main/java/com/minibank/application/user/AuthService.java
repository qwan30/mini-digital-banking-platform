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
}
