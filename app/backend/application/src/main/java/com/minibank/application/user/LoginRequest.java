package com.minibank.application.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Command DTO for {@code POST /api/v1/auth/login}.
 *
 * @param email login email address
 * @param password plaintext password supplied by the caller
 */
public record LoginRequest(
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(max = 72) String password
) {
}
