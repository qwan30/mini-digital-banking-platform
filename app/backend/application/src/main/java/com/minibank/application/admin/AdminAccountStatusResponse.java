package com.minibank.application.admin;

import com.minibank.domain.account.AccountStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminAccountStatusResponse(
    UUID accountId,
    AccountStatus status,
    UUID actorId,
    String reason,
    Instant changedAt
) {
}
