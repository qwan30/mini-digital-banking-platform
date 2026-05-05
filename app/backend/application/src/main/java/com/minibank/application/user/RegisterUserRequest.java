package com.minibank.application.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Command DTO for {@code POST /api/v1/auth/register}.
 *
 * <p>Per API Contract §2.1:
 * <ul>
 *   <li>{@code email} — valid email format, max 255 chars, unique;</li>
 *   <li>{@code password} — min 8 chars, at least 1 uppercase + 1 digit;</li>
 *   <li>{@code fullName} — 2–100 chars.</li>
 * </ul>
 * </p>
 */
public record RegisterUserRequest(
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(min = 8, max = 72)
    @Pattern(regexp = ".*[A-Z].*", message = "must contain at least one uppercase letter")
    @Pattern(regexp = ".*\\d.*", message = "must contain at least one digit")
    String password,
    @NotBlank @Size(min = 2, max = 100) String fullName
) {
}
