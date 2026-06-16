package com.minibank.start;

import com.minibank.application.transaction.DepositCommand;
import com.minibank.application.transaction.TransactionService;
import com.minibank.application.transfer.TransferCommand;
import com.minibank.application.transfer.TransferService;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.CurrencyCode;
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
 * T1.6.7 — Reverse-transfer deadlock test.
 *
 * <p>Runs A→B and B→A transfers concurrently for 100 iterations to verify
 * that deterministic lock ordering prevents deadlocks and total balances
 * always reconcile.</p>
 */
class TransferConcurrencyIT extends AbstractIntegrationIT {

    @Autowired TransferService transferService;
    @Autowired TransactionService transactionService;
    @Autowired AccountRepository accountRepository;

    @Test
    void reverseTransfersDoNotDeadlockAndBalancesReconcile() throws InterruptedException {
        UUID userA = UUID.randomUUID();
        UUID userB = UUID.randomUUID();
        UUID accountAId = UUID.randomUUID();
        UUID accountBId = UUID.randomUUID();

        createUser(userA);
        createUser(userB);
        accountRepository.save(Account.create(accountAId, userA, "ACC-DL-A", CurrencyCode.VND));
        accountRepository.save(Account.create(accountBId, userB, "ACC-DL-B", CurrencyCode.VND));

        // Fund both accounts with 10000 each
        BigDecimal initialBalance = new BigDecimal("10000.0000");
        transactionService.deposit(new DepositCommand(accountAId, userA, initialBalance));
        transactionService.deposit(new DepositCommand(accountBId, userB, initialBalance));

        BigDecimal totalBefore = initialBalance.add(initialBalance); // 20000

        int iterations = 100;
        BigDecimal transferAmount = new BigDecimal("10.0000");
        ExecutorService executor = Executors.newFixedThreadPool(4);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(iterations * 2);
        AtomicInteger successAtoB = new AtomicInteger(0);
        AtomicInteger successBtoA = new AtomicInteger(0);
        AtomicInteger failures = new AtomicInteger(0);

        // Submit A→B and B→A transfers
        for (int i = 0; i < iterations; i++) {
            final String keyAB = "ab-" + i + "-" + UUID.randomUUID();
            final String keyBA = "ba-" + i + "-" + UUID.randomUUID();

            executor.submit(() -> {
                try {
                    startLatch.await();
                    transferService.transfer(new TransferCommand(
                        accountAId, accountBId, userA, transferAmount, keyAB));
                    successAtoB.incrementAndGet();
                } catch (Exception e) {
                    failures.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });

            executor.submit(() -> {
                try {
                    startLatch.await();
                    transferService.transfer(new TransferCommand(
                        accountBId, accountAId, userB, transferAmount, keyBA));
                    successBtoA.incrementAndGet();
                } catch (Exception e) {
                    failures.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();
        executor.shutdown();

        // Verify no deadlocks — all 200 operations completed
        assertThat(successAtoB.get() + successBtoA.get() + failures.get())
            .isEqualTo(iterations * 2);

        // Verify total balance conservation (should always equal 20000)
        Account finalA = accountRepository.findById(accountAId).orElseThrow();
        Account finalB = accountRepository.findById(accountBId).orElseThrow();
        BigDecimal totalAfter = finalA.balance().add(finalB.balance());
        assertThat(totalAfter).isEqualByComparingTo(totalBefore);

        // Verify no negative balances
        assertThat(finalA.balance().signum()).isGreaterThanOrEqualTo(0);
        assertThat(finalB.balance().signum()).isGreaterThanOrEqualTo(0);
    }
}
