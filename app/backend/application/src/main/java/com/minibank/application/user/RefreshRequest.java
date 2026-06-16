package com.minibank.application.user;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for refreshing access tokens.
 */
public record RefreshRequest(
    @NotBlank(message = "Refresh token is required")
    String refreshToken
) {}
