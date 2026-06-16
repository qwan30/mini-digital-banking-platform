package com.minibank.application.transfer;

import com.minibank.application.audit.AuditService;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditResult;
import com.minibank.domain.idempotency.IdempotencyLog;
import com.minibank.domain.shared.event.EventPublisher;
import com.minibank.domain.idempotency.IdempotencyLogRepository;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.transaction.Transaction;
import com.minibank.domain.transaction.TransactionRepository;
import com.minibank.domain.transaction.TransactionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Default {@link TransferService} implementation.
 *
 * <p>Locks both accounts in deterministic UUID order (smaller UUID first) to
 * prevent deadlocks. Supports idempotency key replay.</p>
 */
@Service
public class TransferServiceImpl implements TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferServiceImpl.class);

    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final IdempotencyLogRepository idempotencyLogs;
    private final EventPublisher eventPublisher;
    private final AuditService auditService;

    public TransferServiceImpl(AccountRepository accounts,
                               TransactionRepository transactions,
                               IdempotencyLogRepository idempotencyLogs,
                               EventPublisher eventPublisher,
                               AuditService auditService) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.idempotencyLogs = idempotencyLogs;
        this.eventPublisher = eventPublisher;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public TransferResponse transfer(TransferCommand command) {
        // 1. Self-transfer check
        if (command.fromAccountId().equals(command.toAccountId())) {
            throw new BusinessRuleException(ErrorCode.SELF_TRANSFER_NOT_ALLOWED, "Cannot transfer to the same account");
        }

        // 2. Validate amount
        if (command.amount() == null || command.amount().signum() <= 0) {
            throw new BusinessRuleException(ErrorCode.VALIDATION_ERROR, "Amount must be positive");
        }

        // 3. Idempotency replay check
        if (command.idempotencyKey() != null && !command.idempotencyKey().isBlank()) {
            var existing = idempotencyLogs.findByKey(command.idempotencyKey());
            if (existing.isPresent()) {
                return parseStoredResponse(existing.get().responsePayload());
            }
        }

        // 4. Lock both accounts in deterministic UUID order (deadlock prevention)
        UUID firstId, secondId;
        if (command.fromAccountId().compareTo(command.toAccountId()) < 0) {
            firstId = command.fromAccountId();
            secondId = command.toAccountId();
        } else {
            firstId = command.toAccountId();
            secondId = command.fromAccountId();
        }

        Account first = accounts.findByIdForUpdate(firstId)
            .orElseThrow(() -> new NotFoundException("Account not found: " + firstId));
        Account second = accounts.findByIdForUpdate(secondId)
            .orElseThrow(() -> new NotFoundException("Account not found: " + secondId));

        // Re-identify sender/receiver from locked accounts
        Account sender = first.id().equals(command.fromAccountId()) ? first : second;
        Account receiver = first.id().equals(command.toAccountId()) ? first : second;

        // 5. Ownership check
        if (!sender.userId().equals(command.callerId())) {
            throw new BusinessRuleException(ErrorCode.FORBIDDEN, "Access denied");
        }

        // 6. Active check
        if (!sender.isActive()) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_NOT_ACTIVE, "Sender account is not active");
        }
        if (!receiver.isActive()) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_NOT_ACTIVE, "Receiver account is not active");
        }

        // 7. Sufficient balance check
        BigDecimal senderBalanceBefore = sender.balance();
        BigDecimal senderBalanceAfter = senderBalanceBefore.subtract(command.amount());
        if (senderBalanceAfter.signum() < 0) {
            throw new BusinessRuleException(ErrorCode.INSUFFICIENT_BALANCE,
                "Insufficient balance for transfer");
        }

        BigDecimal receiverBalanceBefore = receiver.balance();
        BigDecimal receiverBalanceAfter = receiverBalanceBefore.add(command.amount());

        // 8. Update account balances
        Instant now = Instant.now();
        accounts.save(new Account(sender.id(), sender.userId(), sender.accountNumber(),
            senderBalanceAfter, sender.currency(), sender.accountType(), sender.status(), sender.createdAt(), now));
        accounts.save(new Account(receiver.id(), receiver.userId(), receiver.accountNumber(),
            receiverBalanceAfter, receiver.currency(), receiver.accountType(), receiver.status(), receiver.createdAt(), now));

        // 9. Create linked ledger rows
        UUID correlationGroupId = UUID.randomUUID();
        Transaction debit = new Transaction(UUID.randomUUID(), sender.id(), TransactionType.TRANSFER_DEBIT,
            command.amount(), senderBalanceBefore, senderBalanceAfter,
            receiver.id(), correlationGroupId, command.idempotencyKey(),
            "Transfer to " + receiver.accountNumber(), now);
        Transaction credit = new Transaction(UUID.randomUUID(), receiver.id(), TransactionType.TRANSFER_CREDIT,
            command.amount(), receiverBalanceBefore, receiverBalanceAfter,
            sender.id(), correlationGroupId, null,
            "Transfer from " + sender.accountNumber(), now);

        transactions.save(debit);
        transactions.save(credit);

        TransferResponse response = new TransferResponse(
            correlationGroupId, sender.id(), receiver.id(), command.amount(),
            senderBalanceAfter, receiverBalanceAfter, now);

        // 10. Store idempotency log
        if (command.idempotencyKey() != null && !command.idempotencyKey().isBlank()) {
            idempotencyLogs.save(new IdempotencyLog(
                command.idempotencyKey(), command.callerId(), "TRANSFER",
                debit.id(), serializeResponse(response), 201, now));
        }

        log.info("transfer from={} to={} amount={} correlationGroupId={}",
            sender.id(), receiver.id(), command.amount(), correlationGroupId);
        auditService.logMoneyMovement(command.callerId(), sender.id(), AuditAction.TRANSFER,
            AuditResult.SUCCESS, correlationGroupId.toString(), "Transfer completed");

        // 11. Publish domain event for downstream consumers (notifications, analytics)
        try {
            eventPublisher.publish(new com.minibank.domain.transaction.TransferCompleted(
                correlationGroupId, sender.id(), receiver.id(), command.amount(),
                sender.currency().name(), now));
        } catch (Exception e) {
            log.warn("Failed to publish TransferCompleted event transferId={}: {}",
                correlationGroupId, e.getMessage());
        }

        return response;
    }

    /**
     * Serialize response as pipe-delimited string to avoid Jackson dependency in
     * the application module.
     */
    private String serializeResponse(TransferResponse r) {
        return String.join("|",
            r.transferId().toString(),
            r.fromAccountId().toString(),
            r.toAccountId().toString(),
            r.amount().toPlainString(),
            r.senderBalanceAfter().toPlainString(),
            r.receiverBalanceAfter().toPlainString(),
            r.createdAt().toString());
    }

    private TransferResponse parseStoredResponse(String data) {
        String[] parts = data.split("\\|");
        return new TransferResponse(
            UUID.fromString(parts[0]),
            UUID.fromString(parts[1]),
            UUID.fromString(parts[2]),
            new BigDecimal(parts[3]),
            new BigDecimal(parts[4]),
            new BigDecimal(parts[5]),
            Instant.parse(parts[6]));
    }
}
