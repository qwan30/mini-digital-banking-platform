package com.minibank.controller.api.admin;

import com.minibank.domain.account.AccountStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminAccountStatusRequest(
    @NotNull AccountStatus status,
    @NotBlank String reason
) {
}
