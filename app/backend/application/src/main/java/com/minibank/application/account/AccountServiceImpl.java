package com.minibank.application.account;

import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountNumberGenerator;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.shared.error.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Default {@link AccountService} implementation.
 *
 * <p>Creates accounts with generated unique numbers, zero balance, and
 * enforces ownership on single-account retrieval.</p>
 */
@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);

    private final AccountRepository accounts;

    public AccountServiceImpl(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    @Transactional
    public AccountResponse createAccount(CreateAccountCommand command) {
        String accountNumber = generateUniqueAccountNumber();
        Account account = Account.create(
            UUID.randomUUID(),
            command.userId(),
            accountNumber,
            command.effectiveCurrency(),
            command.effectiveAccountType());
        Account saved = accounts.save(account);
        log.info("account created accountId={} userId={}", saved.id(), saved.userId());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> listAccounts(UUID userId) {
        return accounts.findByUserId(userId).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID accountId, UUID callerId) {
        Account account = accounts.findById(accountId)
            .orElseThrow(() -> new NotFoundException("Account not found"));
        if (!account.userId().equals(callerId)) {
            throw new BusinessRuleException(ErrorCode.FORBIDDEN, "Access denied");
        }
        return toResponse(account);
    }

    private String generateUniqueAccountNumber() {
        String number;
        int attempts = 0;
        do {
            number = AccountNumberGenerator.generate();
            attempts++;
            if (attempts > 10) {
                throw new IllegalStateException("Failed to generate unique account number");
            }
        } while (accounts.existsByAccountNumber(number));
        return number;
    }

    private AccountResponse toResponse(Account a) {
        return new AccountResponse(a.id(), a.userId(), a.accountNumber(),
            a.balance(), a.currency(), a.accountType(), a.status(), a.createdAt());
    }
}
