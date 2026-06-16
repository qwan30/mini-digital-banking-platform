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
            BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.FROZEN,
            Instant.now(), Instant.now());
        assertThat(account.isActive()).isFalse();
    }

    @Test
    void rejectsNegativeBalance() {
        assertThatThrownBy(() -> new Account(
            UUID.randomUUID(), UUID.randomUUID(), "ACC-NEG",
            new BigDecimal("-1.00"), CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE,
            Instant.now(), Instant.now()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("balance must not be negative");
    }

    @Test
    void rejectsBlankAccountNumber() {
        assertThatThrownBy(() -> new Account(
            UUID.randomUUID(), UUID.randomUUID(), "  ",
            BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE,
            Instant.now(), Instant.now()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("accountNumber");
    }

    @Test
    void rejectsNullUserId() {
        assertThatThrownBy(() -> new Account(
            UUID.randomUUID(), null, "ACC-X",
            BigDecimal.ZERO, CurrencyCode.VND, AccountType.CHECKING, AccountStatus.ACTIVE,
            Instant.now(), Instant.now()))
            .isInstanceOf(NullPointerException.class);
    }

    // ── Wave 1.1 RED — AccountType tests ──

    @Test
    void createAccount_withCheckingType_setsTypeCorrectly() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Account account = Account.create(id, userId, "ACC-CHK01", CurrencyCode.VND, AccountType.CHECKING);

        assertThat(account.accountType()).isEqualTo(AccountType.CHECKING);
    }

    @Test
    void createAccount_withSavingsType_setsTypeCorrectly() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Account account = Account.create(id, userId, "ACC-SAV01", CurrencyCode.VND, AccountType.SAVINGS);

        assertThat(account.accountType()).isEqualTo(AccountType.SAVINGS);
    }

    @Test
    void createAccount_withCurrentType_setsTypeCorrectly() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Account account = Account.create(id, userId, "ACC-CUR01", CurrencyCode.VND, AccountType.CURRENT);

        assertThat(account.accountType()).isEqualTo(AccountType.CURRENT);
    }

    @Test
    void createAccount_withNullType_throwsValidation() {
        assertThatThrownBy(() -> Account.create(
            UUID.randomUUID(), UUID.randomUUID(), "ACC-NUL01", CurrencyCode.VND, null))
            .isInstanceOf(NullPointerException.class);
    }

    // ── Wave 1.1 RED — VND-only currency enforcement ──

    @Test
    void createAccount_defaultCurrency_isVND() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Account account = Account.create(id, userId, "ACC-DEF01", AccountType.CHECKING);

        assertThat(account.currency()).isEqualTo(CurrencyCode.VND);
    }

    @Test
    void createAccount_withNonVndCurrency_throwsBusinessRule() {
        assertThatThrownBy(() -> Account.create(
            UUID.randomUUID(), UUID.randomUUID(), "ACC-USD01", CurrencyCode.USD, AccountType.CHECKING))
            .isInstanceOf(com.minibank.domain.shared.error.BusinessRuleException.class);
    }

    // ── Wave 1.2 RED — Account Lifecycle State Machine ──

    @Test
    void freeze_fromActive_returnsFrozenAccount() {
        Account account = Account.create(UUID.randomUUID(), UUID.randomUUID(), "ACC-FR01", AccountType.CHECKING);
        Account frozen = account.freeze();

        assertThat(frozen.status()).isEqualTo(AccountStatus.FROZEN);
        assertThat(frozen.isActive()).isFalse();
        assertThat(frozen.updatedAt()).isAfterOrEqualTo(account.updatedAt());
    }

    @Test
    void activate_fromFrozen_returnsActiveAccount() {
        Account account = Account.create(UUID.randomUUID(), UUID.randomUUID(), "ACC-ACT01", AccountType.CHECKING);
        Account frozen = account.freeze();
        Account reactivated = frozen.activate();

        assertThat(reactivated.status()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(reactivated.isActive()).isTrue();
    }

    @Test
    void close_fromActive_returnsClosedAccount() {
        Account account = Account.create(UUID.randomUUID(), UUID.randomUUID(), "ACC-CL01", AccountType.CHECKING);
        Account closed = account.close();

        assertThat(closed.status()).isEqualTo(AccountStatus.CLOSED);
        assertThat(closed.isActive()).isFalse();
    }

    @Test
    void close_fromFrozen_returnsClosedAccount() {
        Account account = Account.create(UUID.randomUUID(), UUID.randomUUID(), "ACC-CLF01", AccountType.SAVINGS);
        Account frozen = account.freeze();
        Account closed = frozen.close();

        assertThat(closed.status()).isEqualTo(AccountStatus.CLOSED);
    }

    @Test
    void freeze_fromFrozen_throwsInvalidTransition() {
        Account frozen = Account.create(UUID.randomUUID(), UUID.randomUUID(), "ACC-FF01", AccountType.CHECKING).freeze();

        assertThatThrownBy(frozen::freeze)
            .isInstanceOf(com.minibank.domain.shared.error.BusinessRuleException.class)
            .hasMessageContaining("Cannot freeze");
    }

    @Test
    void activate_fromActive_throwsInvalidTransition() {
        Account active = Account.create(UUID.randomUUID(), UUID.randomUUID(), "ACC-AA01", AccountType.CHECKING);

        assertThatThrownBy(active::activate)
            .isInstanceOf(com.minibank.domain.shared.error.BusinessRuleException.class)
            .hasMessageContaining("Cannot activate");
    }

    @Test
    void close_fromClosed_throwsInvalidTransition() {
        Account closed = Account.create(UUID.randomUUID(), UUID.randomUUID(), "ACC-CC01", AccountType.CHECKING).close();

        assertThatThrownBy(closed::close)
            .isInstanceOf(com.minibank.domain.shared.error.BusinessRuleException.class)
            .hasMessageContaining("Cannot close");
    }

    @Test
    void freeze_fromClosed_throwsTerminalState() {
        Account closed = Account.create(UUID.randomUUID(), UUID.randomUUID(), "ACC-CF01", AccountType.CHECKING).close();

        assertThatThrownBy(closed::freeze)
            .isInstanceOf(com.minibank.domain.shared.error.BusinessRuleException.class)
            .hasMessageContaining("closed");
    }
}
