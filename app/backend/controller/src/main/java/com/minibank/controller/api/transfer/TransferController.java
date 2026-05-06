package com.minibank.controller.api.transfer;

import com.minibank.application.transfer.TransferCommand;
import com.minibank.application.transfer.TransferResponse;
import com.minibank.application.transfer.TransferService;
import com.minibank.controller.shared.api.ApiResponse;
import com.minibank.controller.shared.api.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Transfer endpoint. Requires {@code X-Idempotency-Key} header for
 * exactly-once transfer semantics.
 */
@RestController
@RequestMapping("/api/v1/transactions")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(
            @Valid @RequestBody TransferRequest request,
            @RequestHeader("X-Idempotency-Key") String idempotencyKey,
            Authentication auth) {
        UUID callerId = UUID.fromString(auth.getName());
        TransferCommand command = new TransferCommand(
            request.fromAccountId(), request.toAccountId(),
            callerId, request.amount(), idempotencyKey);
        TransferResponse result = transferService.transfer(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponses.ok(result));
    }

    /**
     * Transfer request body.
     */
    public record TransferRequest(
        @NotNull UUID fromAccountId,
        @NotNull UUID toAccountId,
        @NotNull @DecimalMin(value = "0.01", message = "Amount must be positive") BigDecimal amount
    ) {}
}
