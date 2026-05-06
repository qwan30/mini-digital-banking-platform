package com.minibank.domain.account;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link Account} domain model (T1.4.1).
 */
class AccountTest {

    @Test
    void createReturnsActiveAccountWithZeroBalance() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Account account = Account.create(id, userId, "ACC-1234567890", CurrencyCode.VND);

        assertThat(account.id()).isEqualTo(id);
        assertThat(account.userId()).isEqualTo(userId);
        assertThat(account.accountNumber()).isEqualTo("ACC-1234567890");
        assertThat(account.balance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(account.currency()).isEqualTo(CurrencyCode.VND);
        assertThat(account.status()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(account.isActive()).isTrue();
        assertThat(account.createdAt()).isNotNull();
        assertThat(account.updatedAt()).isNotNull();
    }

    @Test
    void isActiveReturnsFalseForFrozenAccount() {
        Account account = new Account(
            UUID.randomUUID(), UUID.randomUUID(), "ACC-999",
            BigDecimal.ZERO, CurrencyCode.VND, AccountStatus.FROZEN,
            Instant.now(), Instant.now());
        assertThat(account.isActive()).isFalse();
    }

    @Test
    void rejectsNegativeBalance() {
        assertThatThrownBy(() -> new Account(
            UUID.randomUUID(), UUID.randomUUID(), "ACC-NEG",
            new BigDecimal("-1.00"), CurrencyCode.VND, AccountStatus.ACTIVE,
            Instant.now(), Instant.now()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("balance must not be negative");
    }

    @Test
    void rejectsBlankAccountNumber() {
        assertThatThrownBy(() -> new Account(
            UUID.randomUUID(), UUID.randomUUID(), "  ",
            BigDecimal.ZERO, CurrencyCode.VND, AccountStatus.ACTIVE,
            Instant.now(), Instant.now()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("accountNumber");
    }

    @Test
    void rejectsNullUserId() {
        assertThatThrownBy(() -> new Account(
            UUID.randomUUID(), null, "ACC-X",
            BigDecimal.ZERO, CurrencyCode.VND, AccountStatus.ACTIVE,
            Instant.now(), Instant.now()))
            .isInstanceOf(NullPointerException.class);
    }
}
