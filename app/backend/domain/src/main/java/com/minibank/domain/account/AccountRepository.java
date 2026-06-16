package com.minibank.domain.account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Domain-side port for {@link Account} persistence.
 * Implemented by the JPA adapter in {@code minibank-infrastructure}.
 */
public interface AccountRepository {

    /** Persist a new account or update an existing one. Returns the stored aggregate. */
    Account save(Account account);

    Optional<Account> findById(UUID id);

    /** Find account by ID with a pessimistic write lock for balance mutations. */
    Optional<Account> findByIdForUpdate(UUID id);

    /** Find all accounts owned by the given user. */
    List<Account> findByUserId(UUID userId);

    /** Find all accounts for admin/back-office review. */
    List<Account> findAll();

    /** Check if an account number is already in use. */
    boolean existsByAccountNumber(String accountNumber);
}
