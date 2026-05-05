package com.minibank.domain.shared.money;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void rejectsNullAmount() {
        assertThatThrownBy(() -> new Money(null, "VND"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsBlankCurrency() {
        assertThatThrownBy(() -> new Money(new BigDecimal("100.00"), ""))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Money(new BigDecimal("100.00"), null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNegativeAmount() {
        assertThatThrownBy(() -> new Money(new BigDecimal("-1"), "VND"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void zeroIsAllowed() {
        Money m = new Money(BigDecimal.ZERO, "VND");
        assertThat(m.amount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void plusAddsAmounts() {
        Money result = new Money(new BigDecimal("100.00"), "VND")
            .plus(new Money(new BigDecimal("50.50"), "VND"));
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("150.50"));
    }

    @Test
    void minusSubtractsAmounts() {
        Money result = new Money(new BigDecimal("100.00"), "VND")
            .minus(new Money(new BigDecimal("30.00"), "VND"));
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("70.00"));
    }

    @Test
    void plusRejectsCurrencyMismatch() {
        Money vnd = new Money(new BigDecimal("100"), "VND");
        Money usd = new Money(new BigDecimal("10"), "USD");
        assertThatThrownBy(() -> vnd.plus(usd))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("currency");
    }

    @Test
    void isLessThanComparesAmounts() {
        Money a = new Money(new BigDecimal("100"), "VND");
        Money b = new Money(new BigDecimal("200"), "VND");
        assertThat(a.isLessThan(b)).isTrue();
        assertThat(b.isLessThan(a)).isFalse();
    }
}
