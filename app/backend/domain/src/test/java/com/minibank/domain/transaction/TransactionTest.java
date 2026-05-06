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
}
