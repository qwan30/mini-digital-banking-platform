package com.minibank.infrastructure.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository over {@link AccountEntity}. Wrapped by
 * {@link AccountRepositoryAdapter} which translates entities into the
 * pure-domain {@code Account} type.
 */
public interface AccountJpaRepository extends JpaRepository<AccountEntity, UUID> {

    List<AccountEntity> findByUserId(UUID userId);

    boolean existsByAccountNumber(String accountNumber);
}
