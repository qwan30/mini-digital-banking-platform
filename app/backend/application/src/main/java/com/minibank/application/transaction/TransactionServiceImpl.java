package com.minibank.application.transaction;

import com.minibank.application.audit.AuditService;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditResult;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.transaction.Transaction;
import com.minibank.domain.transaction.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Default {@link TransactionService} implementation.
 *
 * <p>Uses pessimistic locking on account rows to ensure balance mutations
 * are serialized and never produce negative balances.</p>
 */
@Service
public class TransactionServiceImpl implements TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);

    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final AuditService auditService;

    public TransactionServiceImpl(AccountRepository accounts, TransactionRepository transactions,
                                  AuditService auditService) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public TransactionResponse deposit(DepositCommand command) {
        validatePositiveAmount(command.amount());

        Account account = accounts.findByIdForUpdate(command.accountId())
            .orElseThrow(() -> new NotFoundException("Account not found"));
        verifyOwnership(account, command.callerId());
        verifyActive(account);

        BigDecimal balanceBefore = account.balance();
        BigDecimal balanceAfter = balanceBefore.add(command.amount());

        Account updated = new Account(
            account.id(), account.userId(), account.accountNumber(),
            balanceAfter, account.currency(), account.accountType(), account.status(),
            account.createdAt(), Instant.now());
        accounts.save(updated);

        Transaction tx = Transaction.deposit(account.id(), command.amount(), balanceBefore, balanceAfter);
        Transaction saved = transactions.save(tx);
        auditService.logMoneyMovement(command.callerId(), account.id(), AuditAction.DEPOSIT,
            AuditResult.SUCCESS, saved.id().toString(), "Deposit completed");
        log.info("deposit accountId={} amount={} balanceAfter={}", account.id(), command.amount(), balanceAfter);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public TransactionResponse withdraw(WithdrawCommand command) {
        validatePositiveAmount(command.amount());

        Account account = accounts.findByIdForUpdate(command.accountId())
            .orElseThrow(() -> new NotFoundException("Account not found"));
        verifyOwnership(account, command.callerId());
        verifyActive(account);

        BigDecimal balanceBefore = account.balance();
        BigDecimal balanceAfter = balanceBefore.subtract(command.amount());
        if (balanceAfter.signum() < 0) {
            throw new BusinessRuleException(ErrorCode.INSUFFICIENT_BALANCE,
                "Insufficient balance for withdrawal");
        }

        Account updated = new Account(
            account.id(), account.userId(), account.accountNumber(),
            balanceAfter, account.currency(), account.accountType(), account.status(),
            account.createdAt(), Instant.now());
        accounts.save(updated);

        Transaction tx = Transaction.withdraw(account.id(), command.amount(), balanceBefore, balanceAfter);
        Transaction saved = transactions.save(tx);
        auditService.logMoneyMovement(command.callerId(), account.id(), AuditAction.WITHDRAW,
            AuditResult.SUCCESS, saved.id().toString(), "Withdraw completed");
        log.info("withdraw accountId={} amount={} balanceAfter={}", account.id(), command.amount(), balanceAfter);
        return toResponse(saved);
    }

    private void validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessRuleException(ErrorCode.VALIDATION_ERROR, "Amount must be positive");
        }
    }

    private void verifyOwnership(Account account, UUID callerId) {
        if (!account.userId().equals(callerId)) {
            throw new BusinessRuleException(ErrorCode.FORBIDDEN, "Access denied");
        }
    }

    private void verifyActive(Account account) {
        if (!account.isActive()) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_NOT_ACTIVE, "Account is not active");
        }
    }

    private TransactionResponse toResponse(Transaction tx) {
        return new TransactionResponse(tx.id(), tx.accountId(), tx.type(),
            tx.amount(), tx.balanceBefore(), tx.balanceAfter(), tx.description(), tx.createdAt());
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<TransactionResponse> history(UUID accountId, UUID callerId,
                                                        com.minibank.domain.transaction.TransactionType type,
                                                        Instant from, Instant to, int page, int size) {
        Account account = accounts.findById(accountId)
            .orElseThrow(() -> new NotFoundException("Account not found"));
        verifyOwnership(account, callerId);

        return transactions.findByAccountIdFiltered(accountId, type, from, to, page, size)
            .stream()
            .map(this::toResponse)
            .toList();
    }
}
