package com.minibank.application.account;

import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.NotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AccountServiceImpl} (T1.4.4).
 */
class AccountServiceImplTest {

    private final AccountRepository accounts = mock(AccountRepository.class);
    private final AccountServiceImpl service = new AccountServiceImpl(accounts);

    @Test
    void createAccountWithDefaultVnd() {
        when(accounts.existsByAccountNumber(any())).thenReturn(false);
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AccountResponse result = service.createAccount(new CreateAccountCommand(UUID.randomUUID()));

        assertThat(result.currency()).isEqualTo(CurrencyCode.VND);
        assertThat(result.balance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.status()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(result.accountNumber()).startsWith("ACC-");
    }

    @Test
    void createAccount_withNonVndCurrency_rejectsWithBusinessRule() {
        when(accounts.existsByAccountNumber(any())).thenReturn(false);
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UUID userId = UUID.randomUUID();
        assertThatThrownBy(() -> service.createAccount(
            new CreateAccountCommand(userId, CurrencyCode.USD, AccountType.CHECKING)))
            .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void listAccountsReturnsOnlyOwnedAccounts() {
        UUID userId = UUID.randomUUID();
        Account a1 = Account.create(UUID.randomUUID(), userId, "ACC-A", CurrencyCode.VND);
        Account a2 = Account.create(UUID.randomUUID(), userId, "ACC-B", CurrencyCode.VND);
        when(accounts.findByUserId(userId)).thenReturn(List.of(a1, a2));

        List<AccountResponse> result = service.listAccounts(userId);

        assertThat(result).hasSize(2);
    }

    @Test
    void getAccountReturnsForOwner() {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        Account account = Account.create(accountId, userId, "ACC-OWN", CurrencyCode.VND);
        when(accounts.findById(accountId)).thenReturn(Optional.of(account));

        AccountResponse result = service.getAccount(accountId, userId);

        assertThat(result.accountId()).isEqualTo(accountId);
    }

    @Test
    void getAccountThrowsForbiddenForNonOwner() {
        UUID ownerId = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        Account account = Account.create(accountId, ownerId, "ACC-X", CurrencyCode.VND);
        when(accounts.findById(accountId)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> service.getAccount(accountId, callerId))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Access denied");
    }

    @Test
    void getAccountThrowsNotFoundForMissing() {
        UUID accountId = UUID.randomUUID();
        when(accounts.findById(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getAccount(accountId, UUID.randomUUID()))
            .isInstanceOf(NotFoundException.class);
    }

    // ── Wave 1.1 RED — AccountType tests ──

    @Test
    void createAccount_passesAccountTypeToCommand() {
        when(accounts.existsByAccountNumber(any())).thenReturn(false);
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UUID userId = UUID.randomUUID();
        AccountResponse result = service.createAccount(
            new CreateAccountCommand(userId, CurrencyCode.VND, AccountType.SAVINGS));

        assertThat(result.accountType()).isEqualTo(AccountType.SAVINGS);
    }

    @Test
    void createAccount_responseSurfacesAccountType() {
        when(accounts.existsByAccountNumber(any())).thenReturn(false);
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UUID userId = UUID.randomUUID();
        AccountResponse result = service.createAccount(
            new CreateAccountCommand(userId, CurrencyCode.VND, AccountType.CHECKING));

        assertThat(result.accountType()).isNotNull();
        assertThat(result.accountType()).isEqualTo(AccountType.CHECKING);
    }

    @Test
    void createAccount_defaultsToCheckingWhenNoType() {
        when(accounts.existsByAccountNumber(any())).thenReturn(false);
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UUID userId = UUID.randomUUID();
        AccountResponse result = service.createAccount(new CreateAccountCommand(userId));

        assertThat(result.accountType()).isEqualTo(AccountType.CHECKING);
    }
}
