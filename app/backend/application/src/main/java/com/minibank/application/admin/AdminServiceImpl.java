package com.minibank.application.admin;

import com.minibank.application.audit.AuditService;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditResult;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository users;
    private final AccountRepository accounts;
    private final AuditService auditService;

    public AdminServiceImpl(UserRepository users, AccountRepository accounts, AuditService auditService) {
        this.users = users;
        this.accounts = accounts;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserResponse> listUsers() {
        return users.findAll().stream()
            .map(this::toUserResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminAccountResponse> listAccounts() {
        return accounts.findAll().stream()
            .map(this::toAccountResponse)
            .toList();
    }

    @Override
    @Transactional
    public AdminAccountStatusResponse changeAccountStatus(AdminAccountStatusChangeCommand command) {
        validate(command);
        Account account = accounts.findById(command.accountId())
            .orElseThrow(() -> new NotFoundException("Account not found"));
        Account changed = applyStatus(account, command.status());
        Account saved = accounts.save(changed);
        auditService.logAdminAction(command.actorId(), saved.id(), AuditAction.ADMIN_STATUS_CHANGE,
            AuditResult.SUCCESS, null, command.reason().trim());
        return new AdminAccountStatusResponse(
            saved.id(),
            saved.status(),
            command.actorId(),
            command.reason().trim(),
            Instant.now());
    }

    private static void validate(AdminAccountStatusChangeCommand command) {
        Objects.requireNonNull(command, "command");
        Objects.requireNonNull(command.actorId(), "actorId");
        Objects.requireNonNull(command.accountId(), "accountId");
        Objects.requireNonNull(command.status(), "status");
        if (command.reason() == null || command.reason().isBlank()) {
            throw new BusinessRuleException(ErrorCode.VALIDATION_ERROR, "Admin status reason is required");
        }
    }

    private static Account applyStatus(Account account, AccountStatus targetStatus) {
        if (account.status() == targetStatus) {
            return account;
        }
        return switch (targetStatus) {
            case ACTIVE -> account.activate();
            case FROZEN -> account.freeze();
            case CLOSED -> account.close();
        };
    }

    private AdminUserResponse toUserResponse(User user) {
        return new AdminUserResponse(
            user.id(),
            user.email(),
            user.fullName(),
            user.status(),
            user.createdAt());
    }

    private AdminAccountResponse toAccountResponse(Account account) {
        return new AdminAccountResponse(
            account.id(),
            account.userId(),
            account.accountNumber(),
            account.balance(),
            account.currency(),
            account.accountType(),
            account.status(),
            account.createdAt());
    }
}
