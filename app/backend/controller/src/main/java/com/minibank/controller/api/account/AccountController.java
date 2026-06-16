package com.minibank.controller.api.account;

import com.minibank.application.account.AccountResponse;
import com.minibank.application.account.AccountService;
import com.minibank.application.account.CreateAccountCommand;
import com.minibank.application.account.CreateAccountRequest;
import com.minibank.controller.shared.api.ApiResponse;
import com.minibank.controller.shared.api.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Account management endpoints under {@code /api/v1/accounts}.
 */
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * Create a new bank account for the authenticated user.
     *
     * @param request optional body with currency preference
     * @param auth    Spring Security authentication from JWT
     * @return HTTP 201 with the created account
     */
    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> create(
            @RequestBody(required = false) CreateAccountRequest request,
            Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        CreateAccountCommand command = new CreateAccountCommand(
            userId,
            request != null ? request.currency() : null,
            request != null ? request.accountType() : null);
        AccountResponse created = accountService.createAccount(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponses.ok(created));
    }

    /**
     * List all accounts owned by the authenticated user.
     *
     * @param auth Spring Security authentication from JWT
     * @return HTTP 200 with list of accounts
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountResponse>>> list(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        List<AccountResponse> accounts = accountService.listAccounts(userId);
        return ResponseEntity.ok(ApiResponses.ok(accounts));
    }

    /**
     * Get a single account by ID. Returns 403 if the caller does not own it.
     *
     * @param id   account UUID path variable
     * @param auth Spring Security authentication from JWT
     * @return HTTP 200 with account details
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountResponse>> getById(
            @PathVariable UUID id, Authentication auth) {
        UUID callerId = UUID.fromString(auth.getName());
        AccountResponse account = accountService.getAccount(id, callerId);
        return ResponseEntity.ok(ApiResponses.ok(account));
    }
}
