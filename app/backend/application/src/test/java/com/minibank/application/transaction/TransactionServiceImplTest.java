package com.minibank.application.transaction;

import com.minibank.application.audit.AuditService;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;
import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditResult;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.transaction.TransactionRepository;
import com.minibank.domain.transaction.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TransactionServiceImpl} (T1.5.4, T1.5.6).
 */
class TransactionServiceImplTest {

    private final AccountRepository accounts = mock(AccountRepository.class);
    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final AuditService auditService = mock(AuditService.class);
    private final TransactionServiceImpl service = new TransactionServiceImpl(accounts, transactions, auditService);

    private final UUID userId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();

    private Account activeAccount(BigDecimal balance) {
        return new Account(accountId, userId, "ACC-TEST", balance,
            CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE, Instant.now(), Instant.now());
    }

    // ─── Deposit ───

    @Test
    void depositSuccessIncreasesBalance() {
        when(accounts.findByIdForUpdate(accountId)).thenReturn(Optional.of(activeAccount(new BigDecimal("100.00"))));
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(transactions.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponse result = service.deposit(new DepositCommand(accountId, userId, new BigDecimal("200.00")));

        assertThat(result.type()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(result.balanceBefore()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(result.balanceAfter()).isEqualByComparingTo(new BigDecimal("300.00"));
        verify(auditService).logMoneyMovement(eq(userId), eq(accountId), eq(AuditAction.DEPOSIT),
            eq(AuditResult.SUCCESS), any(), eq("Deposit completed"));
    }

    @Test
    void depositThrowsForNonOwner() {
        when(accounts.findByIdForUpdate(accountId)).thenReturn(Optional.of(activeAccount(BigDecimal.ZERO)));
        assertThatThrownBy(() -> service.deposit(new DepositCommand(accountId, UUID.randomUUID(), BigDecimal.ONE)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Access denied");
    }

    @Test
    void depositThrowsForInactiveAccount() {
        Account frozen = new Account(accountId, userId, "ACC-F", BigDecimal.ZERO,
            CurrencyCode.VND, AccountType.CHECKING, AccountStatus.FROZEN, Instant.now(), Instant.now());
        when(accounts.findByIdForUpdate(accountId)).thenReturn(Optional.of(frozen));
        assertThatThrownBy(() -> service.deposit(new DepositCommand(accountId, userId, BigDecimal.ONE)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not active");
    }

    @Test
    void depositThrowsForInvalidAmount() {
        assertThatThrownBy(() -> service.deposit(new DepositCommand(accountId, userId, BigDecimal.ZERO)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("positive");
    }

    // ─── Withdraw ───

    @Test
    void withdrawSuccessDecreasesBalance() {
        when(accounts.findByIdForUpdate(accountId)).thenReturn(Optional.of(activeAccount(new BigDecimal("1000.00"))));
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(transactions.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponse result = service.withdraw(new WithdrawCommand(accountId, userId, new BigDecimal("600.00")));

        assertThat(result.type()).isEqualTo(TransactionType.WITHDRAW);
        assertThat(result.balanceBefore()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(result.balanceAfter()).isEqualByComparingTo(new BigDecimal("400.00"));
        verify(auditService).logMoneyMovement(eq(userId), eq(accountId), eq(AuditAction.WITHDRAW),
            eq(AuditResult.SUCCESS), any(), eq("Withdraw completed"));
    }

    @Test
    void withdrawThrowsForInsufficientBalance() {
        when(accounts.findByIdForUpdate(accountId)).thenReturn(Optional.of(activeAccount(new BigDecimal("100.00"))));
        assertThatThrownBy(() -> service.withdraw(new WithdrawCommand(accountId, userId, new BigDecimal("500.00"))))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Insufficient");
    }

    @Test
    void withdrawThrowsForNonOwner() {
        when(accounts.findByIdForUpdate(accountId)).thenReturn(Optional.of(activeAccount(new BigDecimal("100.00"))));
        assertThatThrownBy(() -> service.withdraw(new WithdrawCommand(accountId, UUID.randomUUID(), BigDecimal.ONE)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Access denied");
    }

    @Test
    void withdrawThrowsForInactiveAccount() {
        Account frozen = new Account(accountId, userId, "ACC-F", new BigDecimal("100.00"),
            CurrencyCode.VND, AccountType.CHECKING, AccountStatus.FROZEN, Instant.now(), Instant.now());
        when(accounts.findByIdForUpdate(accountId)).thenReturn(Optional.of(frozen));
        assertThatThrownBy(() -> service.withdraw(new WithdrawCommand(accountId, userId, BigDecimal.ONE)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not active");
    }

    @Test
    void withdrawThrowsForMissingAccount() {
        when(accounts.findByIdForUpdate(accountId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.withdraw(new WithdrawCommand(accountId, userId, BigDecimal.ONE)))
            .isInstanceOf(NotFoundException.class);
    }
}
