package com.minibank.controller.api.transaction;

import com.minibank.application.transaction.DepositCommand;
import com.minibank.application.transaction.TransactionResponse;
import com.minibank.application.transaction.TransactionService;
import com.minibank.application.transaction.WithdrawCommand;
import com.minibank.controller.shared.api.ApiResponse;
import com.minibank.controller.shared.api.ApiResponses;
import com.minibank.domain.transaction.TransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Transaction endpoints under {@code /api/v1/accounts/{id}}.
 */
@RestController
@RequestMapping("/api/v1/accounts/{id}")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Deposit funds into an account.
     */
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            @PathVariable UUID id,
            @Valid @RequestBody DepositRequest request,
            Authentication auth) {
        UUID callerId = UUID.fromString(auth.getName());
        DepositCommand command = new DepositCommand(id, callerId, request.amount());
        TransactionResponse result = transactionService.deposit(command);
        return ResponseEntity.ok(ApiResponses.ok(result));
    }

    /**
     * Withdraw funds from an account.
     */
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            @PathVariable UUID id,
            @Valid @RequestBody WithdrawRequest request,
            Authentication auth) {
        UUID callerId = UUID.fromString(auth.getName());
        WithdrawCommand command = new WithdrawCommand(id, callerId, request.amount());
        TransactionResponse result = transactionService.withdraw(command);
        return ResponseEntity.ok(ApiResponses.ok(result));
    }

    /**
     * Retrieve paginated transaction history for an account.
     * Optional filters: type, from, to.
     */
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> history(
            @PathVariable UUID id,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication auth) {
        UUID callerId = UUID.fromString(auth.getName());
        List<TransactionResponse> list = transactionService.history(id, callerId, type, from, to, page, size);
        return ResponseEntity.ok(ApiResponses.ok(list));
    }

    /**
     * Request body for deposit.
     */
    public record DepositRequest(
        @NotNull @DecimalMin(value = "0.01", message = "Amount must be positive") BigDecimal amount
    ) {}

    /**
     * Request body for withdraw.
     */
    public record WithdrawRequest(
        @NotNull @DecimalMin(value = "0.01", message = "Amount must be positive") BigDecimal amount
    ) {}
}

