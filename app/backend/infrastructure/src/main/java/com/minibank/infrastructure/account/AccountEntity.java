package com.minibank.infrastructure.account;

import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * JPA persistence entity for the {@code accounts} table. Lives only in the infrastructure
 * module so the pure-domain {@link Account} record stays free of JPA annotations.
 */
@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "account_number", nullable = false, unique = true, length = 20)
    private String accountNumber;

    @Column(name = "balance", nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AccountEntity() {
        // required by JPA
    }

    public AccountEntity(UUID id, UUID userId, String accountNumber, BigDecimal balance,
                         String currency, AccountType accountType, AccountStatus status,
                         Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.currency = currency;
        this.accountType = accountType;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static AccountEntity fromDomain(Account a) {
        return new AccountEntity(a.id(), a.userId(), a.accountNumber(), a.balance(),
            a.currency().name(), a.accountType(), a.status(), a.createdAt(), a.updatedAt());
    }

    public Account toDomain() {
        return new Account(id, userId, accountNumber, balance,
            CurrencyCode.valueOf(currency), accountType, status, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getBalance() { return balance; }
    public String getCurrency() { return currency; }
    public AccountType getAccountType() { return accountType; }
    public AccountStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
