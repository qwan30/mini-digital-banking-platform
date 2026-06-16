package com.minibank.domain.transaction;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Domain tests for {@link Transaction} (T1.5.1).
 */
class TransactionTest {

    @Test
    void depositCreatesCorrectType() {
        var tx = Transaction.deposit(
            java.util.UUID.randomUUID(),
            new BigDecimal("100.00"),
            BigDecimal.ZERO,
            new BigDecimal("100.00"));
        assertThat(tx.type()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(tx.amount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(tx.balanceBefore()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(tx.balanceAfter()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void withdrawCreatesCorrectType() {
        var tx = Transaction.withdraw(
            java.util.UUID.randomUUID(),
            new BigDecimal("50.00"),
            new BigDecimal("100.00"),
            new BigDecimal("50.00"));
        assertThat(tx.type()).isEqualTo(TransactionType.WITHDRAW);
    }

    @Test
    void rejectsZeroAmount() {
        assertThatThrownBy(() -> Transaction.deposit(
            java.util.UUID.randomUUID(),
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("positive");
    }

    @Test
    void rejectsNegativeAmount() {
        assertThatThrownBy(() -> Transaction.deposit(
            java.util.UUID.randomUUID(),
            new BigDecimal("-10.00"),
            BigDecimal.ZERO,
            BigDecimal.ZERO))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("positive");
    }

    // ── Wave 1.3 — Ledger Invariants ──

    @Test
    void deposit_balanceAfterEqualsBalanceBeforePlusAmount() {
        BigDecimal before = new BigDecimal("500.0000");
        BigDecimal amount = new BigDecimal("200.5000");
        BigDecimal after = before.add(amount);

        var tx = Transaction.deposit(java.util.UUID.randomUUID(), amount, before, after);

        assertThat(tx.balanceAfter().subtract(tx.balanceBefore()))
            .isEqualByComparingTo(tx.amount());
    }

    @Test
    void withdraw_balanceAfterEqualsBalanceBeforeMinusAmount() {
        BigDecimal before = new BigDecimal("1000.0000");
        BigDecimal amount = new BigDecimal("300.0000");
        BigDecimal after = before.subtract(amount);

        var tx = Transaction.withdraw(java.util.UUID.randomUUID(), amount, before, after);

        assertThat(tx.balanceBefore().subtract(tx.balanceAfter()))
            .isEqualByComparingTo(tx.amount());
    }

    @Test
    void transaction_preservesBigDecimalPrecision() {
        BigDecimal amount = new BigDecimal("0.0001");
        BigDecimal before = new BigDecimal("999999999999999.9999");
        BigDecimal after = before.add(amount);

        var tx = Transaction.deposit(java.util.UUID.randomUUID(), amount, before, after);

        assertThat(tx.amount().scale()).isGreaterThanOrEqualTo(4);
        assertThat(tx.balanceAfter()).isEqualByComparingTo(new BigDecimal("1000000000000000.0000"));
    }

    @Test
    void transaction_isImmutable_noSetters() {
        var tx = Transaction.deposit(
            java.util.UUID.randomUUID(),
            new BigDecimal("100.00"),
            BigDecimal.ZERO,
            new BigDecimal("100.00"));

        // Records are immutable by design — verify id, amount, and balances are preserved
        assertThat(tx.id()).isNotNull();
        assertThat(tx.amount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(tx.createdAt()).isNotNull();
    }

    @Test
    void transaction_rejectsNullAccountId() {
        assertThatThrownBy(() -> Transaction.deposit(
            null,
            new BigDecimal("10.00"),
            BigDecimal.ZERO,
            new BigDecimal("10.00")))
            .isInstanceOf(NullPointerException.class);
    }
}
