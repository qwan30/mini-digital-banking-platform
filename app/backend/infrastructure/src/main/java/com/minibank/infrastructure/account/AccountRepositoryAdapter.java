package com.minibank.infrastructure.account;

import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter implementing the domain {@link AccountRepository} port on top of
 * {@link AccountJpaRepository}.
 *
 * <p>Maps between {@link AccountEntity} (JPA) and {@link Account} (pure domain)
 * at the boundary, so service-layer code never touches JPA types.</p>
 */
@Component
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpa;

    public AccountRepositoryAdapter(AccountJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Account save(Account account) {
        AccountEntity saved = jpa.save(AccountEntity.fromDomain(account));
        return saved.toDomain();
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return jpa.findById(id).map(AccountEntity::toDomain);
    }

    @Override
    public Optional<Account> findByIdForUpdate(UUID id) {
        return jpa.findByIdForUpdate(id).map(AccountEntity::toDomain);
    }

    @Override
    public List<Account> findByUserId(UUID userId) {
        return jpa.findByUserId(userId).stream()
            .map(AccountEntity::toDomain)
            .toList();
    }

    @Override
    public List<Account> findAll() {
        return jpa.findAll().stream()
            .map(AccountEntity::toDomain)
            .toList();
    }

    @Override
    public boolean existsByAccountNumber(String accountNumber) {
        return jpa.existsByAccountNumber(accountNumber);
    }
}
