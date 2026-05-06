package com.minibank.application.transfer;

import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.account.CurrencyCode;
import com.minibank.domain.idempotency.IdempotencyLog;
import com.minibank.domain.idempotency.IdempotencyLogRepository;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.shared.event.EventPublisher;
import com.minibank.domain.transaction.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TransferServiceImpl} (T1.6.4).
 */
class TransferServiceImplTest {

    private final AccountRepository accounts = mock(AccountRepository.class);
    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final IdempotencyLogRepository idempotencyLogs = mock(IdempotencyLogRepository.class);
    private final EventPublisher eventPublisher = mock(EventPublisher.class);
    private final TransferServiceImpl service = new TransferServiceImpl(
        accounts, transactions, idempotencyLogs, eventPublisher);

    private final UUID userA = UUID.randomUUID();
    private final UUID userB = UUID.randomUUID();
    private final UUID accA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID accB = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private Account account(UUID id, UUID userId, BigDecimal balance) {
        return new Account(id, userId, "ACC-" + id.toString().substring(0, 8), balance,
            CurrencyCode.VND, AccountStatus.ACTIVE, Instant.now(), Instant.now());
    }

    @Test
    void happyPathTransfer() {
        when(accounts.findByIdForUpdate(accA)).thenReturn(Optional.of(account(accA, userA, new BigDecimal("1000"))));
        when(accounts.findByIdForUpdate(accB)).thenReturn(Optional.of(account(accB, userB, new BigDecimal("500"))));
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(transactions.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(idempotencyLogs.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TransferResponse result = service.transfer(
            new TransferCommand(accA, accB, userA, new BigDecimal("200"), "key-1"));

        assertThat(result.senderBalanceAfter()).isEqualByComparingTo(new BigDecimal("800"));
        assertThat(result.receiverBalanceAfter()).isEqualByComparingTo(new BigDecimal("700"));
    }

    @Test
    void selfTransferThrows() {
        assertThatThrownBy(() -> service.transfer(
            new TransferCommand(accA, accA, userA, new BigDecimal("100"), "key-2")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("same account");
    }

    @Test
    void insufficientBalanceThrows() {
        when(accounts.findByIdForUpdate(accA)).thenReturn(Optional.of(account(accA, userA, new BigDecimal("50"))));
        when(accounts.findByIdForUpdate(accB)).thenReturn(Optional.of(account(accB, userB, BigDecimal.ZERO)));

        assertThatThrownBy(() -> service.transfer(
            new TransferCommand(accA, accB, userA, new BigDecimal("100"), "key-3")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Insufficient");
    }

    @Test
    void nonOwnerThrows() {
        when(accounts.findByIdForUpdate(accA)).thenReturn(Optional.of(account(accA, userA, new BigDecimal("1000"))));
        when(accounts.findByIdForUpdate(accB)).thenReturn(Optional.of(account(accB, userB, BigDecimal.ZERO)));

        assertThatThrownBy(() -> service.transfer(
            new TransferCommand(accA, accB, userB, new BigDecimal("100"), "key-4")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Access denied");
    }

    @Test
    void inactiveAccountThrows() {
        Account frozen = new Account(accA, userA, "ACC-F", new BigDecimal("1000"),
            CurrencyCode.VND, AccountStatus.FROZEN, Instant.now(), Instant.now());
        when(accounts.findByIdForUpdate(accA)).thenReturn(Optional.of(frozen));
        when(accounts.findByIdForUpdate(accB)).thenReturn(Optional.of(account(accB, userB, BigDecimal.ZERO)));

        assertThatThrownBy(() -> service.transfer(
            new TransferCommand(accA, accB, userA, new BigDecimal("100"), "key-5")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not active");
    }

    @Test
    void missingAccountThrows() {
        when(accounts.findByIdForUpdate(accA)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.transfer(
            new TransferCommand(accA, accB, userA, new BigDecimal("100"), "key-6")))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void idempotencyReplayReturnsCachedResponse() {
        // Pipe-delimited format matching serializeResponse
        String payload = String.join("|",
            "11111111-1111-1111-1111-111111111111",
            accA.toString(),
            accB.toString(),
            "100",
            "900",
            "600",
            "2026-01-01T00:00:00Z");
        when(idempotencyLogs.findByKey("dup-key")).thenReturn(Optional.of(
            new IdempotencyLog("dup-key", userA, "TRANSFER", null, payload, 201, Instant.now())));

        TransferResponse result = service.transfer(
            new TransferCommand(accA, accB, userA, new BigDecimal("100"), "dup-key"));

        assertThat(result.senderBalanceAfter()).isEqualByComparingTo(new BigDecimal("900"));
    }
}
