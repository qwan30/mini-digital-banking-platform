package com.minibank.application.admin;

import com.minibank.domain.account.AccountStatus;

import java.util.UUID;

public record AdminAccountStatusChangeCommand(
    UUID actorId,
    UUID accountId,
    AccountStatus status,
    String reason
) {
}
