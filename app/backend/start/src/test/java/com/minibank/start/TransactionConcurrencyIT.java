package com.minibank.start;

import com.minibank.application.transaction.DepositCommand;
import com.minibank.application.transaction.TransactionService;
import com.minibank.application.transaction.WithdrawCommand;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.CurrencyCode;
import com.minibank.domain.shared.error.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * T1.5.8 — Concurrent withdraw integration test.
 *
 * <p>Ensures that concurrent withdrawals serialized by pessimistic locking never make
 * the balance negative and that the success count reconciles with the final balance.</p>
 */
class TransactionConcurrencyIT extends AbstractIntegrationIT {

    @Autowired TransactionService transactionService;
    @Autowired AccountRepository accountRepository;

    @Test
    void concurrentWithdrawalsNeverProduceNegativeBalance() throws InterruptedException {
        // Setup: create user and account with 1000 balance
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        createUser(userId);
        Account account = Account.create(accountId, userId, "ACC-CONC-001", CurrencyCode.VND);
        accountRepository.save(account);

        // Deposit 1000 to establish balance
        transactionService.deposit(new DepositCommand(accountId, userId, new BigDecimal("1000.0000")));

        // Attempt 20 concurrent withdrawals of 100 each (only 10 should succeed)
        int threadCount = 20;
        BigDecimal withdrawAmount = new BigDecimal("100.0000");
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    transactionService.withdraw(new WithdrawCommand(accountId, userId, withdrawAmount));
                    successCount.incrementAndGet();
                } catch (BusinessRuleException e) {
                    failCount.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Fire all threads at once
        startLatch.countDown();
        doneLatch.await();
        executor.shutdown();

        // Verify: exactly 10 should succeed (1000 / 100)
        assertThat(successCount.get()).isEqualTo(10);
        assertThat(failCount.get()).isEqualTo(10);

        // Verify: final balance is exactly 0
        Account finalAccount = accountRepository.findById(accountId).orElseThrow();
        assertThat(finalAccount.balance()).isEqualByComparingTo(BigDecimal.ZERO);

        // Verify: balance is never negative
        assertThat(finalAccount.balance().signum()).isGreaterThanOrEqualTo(0);
    }
}
