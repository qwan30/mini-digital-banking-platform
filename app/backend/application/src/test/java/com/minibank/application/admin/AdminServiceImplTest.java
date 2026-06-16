package com.minibank.application.admin;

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
import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import com.minibank.domain.user.UserStatus;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminServiceImplTest {

    private final UserRepository users = mock(UserRepository.class);
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final AuditService auditService = mock(AuditService.class);
    private final AdminServiceImpl service = new AdminServiceImpl(users, accounts, auditService);

    @Test
    void listUsersReturnsAllUsersWithoutPasswordHashes() {
        User first = user("first@example.com", UserStatus.ACTIVE);
        User second = user("second@example.com", UserStatus.SUSPENDED);
        when(users.findAll()).thenReturn(List.of(first, second));

        List<AdminUserResponse> result = service.listUsers();

        assertThat(result).extracting(AdminUserResponse::email)
            .containsExactly("first@example.com", "second@example.com");
        assertThat(result).extracting(AdminUserResponse::status)
            .containsExactly(UserStatus.ACTIVE, UserStatus.SUSPENDED);
    }

    @Test
    void listAccountsReturnsAllAccounts() {
        Account first = activeAccount(UUID.randomUUID());
        Account second = activeAccount(UUID.randomUUID());
        when(accounts.findAll()).thenReturn(List.of(first, second));

        List<AdminAccountResponse> result = service.listAccounts();

        assertThat(result).extracting(AdminAccountResponse::accountId)
            .containsExactly(first.id(), second.id());
    }

    @Test
    void changeAccountStatusToFrozenRecordsActorAndReason() {
        UUID actorId = UUID.randomUUID();
        Account account = activeAccount(UUID.randomUUID());
        when(accounts.findById(account.id())).thenReturn(Optional.of(account));
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AdminAccountStatusResponse result = service.changeAccountStatus(
            new AdminAccountStatusChangeCommand(actorId, account.id(), AccountStatus.FROZEN, "Risk review"));

        assertThat(result.accountId()).isEqualTo(account.id());
        assertThat(result.status()).isEqualTo(AccountStatus.FROZEN);
        assertThat(result.actorId()).isEqualTo(actorId);
        assertThat(result.reason()).isEqualTo("Risk review");
        verify(accounts).save(any(Account.class));
        verify(auditService).logAdminAction(actorId, account.id(), AuditAction.ADMIN_STATUS_CHANGE,
            AuditResult.SUCCESS, null, "Risk review");
    }

    @Test
    void changeAccountStatusToActiveFromFrozenRecordsActorAndReason() {
        UUID actorId = UUID.randomUUID();
        Account account = activeAccount(UUID.randomUUID()).freeze();
        when(accounts.findById(account.id())).thenReturn(Optional.of(account));
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AdminAccountStatusResponse result = service.changeAccountStatus(
            new AdminAccountStatusChangeCommand(actorId, account.id(), AccountStatus.ACTIVE, "Review cleared"));

        assertThat(result.status()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(result.actorId()).isEqualTo(actorId);
        assertThat(result.reason()).isEqualTo("Review cleared");
    }

    @Test
    void changeAccountStatusToClosedRecordsActorAndReason() {
        UUID actorId = UUID.randomUUID();
        Account account = activeAccount(UUID.randomUUID());
        when(accounts.findById(account.id())).thenReturn(Optional.of(account));
        when(accounts.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AdminAccountStatusResponse result = service.changeAccountStatus(
            new AdminAccountStatusChangeCommand(actorId, account.id(), AccountStatus.CLOSED, "Customer requested"));

        assertThat(result.status()).isEqualTo(AccountStatus.CLOSED);
        assertThat(result.actorId()).isEqualTo(actorId);
        assertThat(result.reason()).isEqualTo("Customer requested");
    }

    @Test
    void changeAccountStatusWithoutReasonRejectsRequest() {
        assertThatThrownBy(() -> service.changeAccountStatus(
            new AdminAccountStatusChangeCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                AccountStatus.FROZEN,
                " ")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("reason");
    }

    @Test
    void changeAccountStatusForMissingAccountThrowsNotFound() {
        UUID accountId = UUID.randomUUID();
        when(accounts.findById(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changeAccountStatus(
            new AdminAccountStatusChangeCommand(
                UUID.randomUUID(),
                accountId,
                AccountStatus.FROZEN,
                "Risk review")))
            .isInstanceOf(NotFoundException.class);
    }

    private static User user(String email, UserStatus status) {
        Instant now = Instant.parse("2026-05-01T10:00:00Z");
        return new User(UUID.randomUUID(), email, "$2a$hash", "Test User", status, now, now);
    }

    private static Account activeAccount(UUID id) {
        Instant now = Instant.parse("2026-05-01T10:00:00Z");
        return new Account(id, UUID.randomUUID(), "ACC-" + id.toString().substring(0, 8),
            new BigDecimal("100.0000"), CurrencyCode.VND, AccountType.CHECKING,
            AccountStatus.ACTIVE, now, now);
    }
}
