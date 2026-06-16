package com.minibank.application.user;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for logging out / revoking refresh tokens.
 */
public record LogoutRequest(
    @NotBlank(message = "Refresh token is required")
    String refreshToken
) {}
