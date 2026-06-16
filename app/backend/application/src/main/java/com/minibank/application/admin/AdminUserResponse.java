package com.minibank.application.admin;

import com.minibank.domain.user.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminUserResponse(
    UUID userId,
    String email,
    String fullName,
    UserStatus status,
    Instant createdAt
) {
}
