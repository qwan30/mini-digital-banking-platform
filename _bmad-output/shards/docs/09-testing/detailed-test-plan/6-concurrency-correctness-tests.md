# 6. Concurrency & Correctness Tests

These are the most important tests for a banking system — and the ones most candidates forget.

> **Testing approach note:** Concurrency tests (`TC-200`–`TC-202`) use `TestRestTemplate` to fire real HTTP requests against the running server. `MockMvc` is single-threaded and does not exercise the servlet container's request dispatch thread pool, so it cannot reliably reproduce race conditions. For all other integration tests, `MockMvc` is preferred for speed and isolation.

## 6.1 TC-200 — Concurrent Withdrawals: No Negative Balance

**Scenario:** Two threads simultaneously withdraw from the same account that only has enough balance for one withdrawal.

```java
@Test
void withdraw_concurrentRequests_balanceNeverGoesNegative() throws InterruptedException {
    // Arrange: account with balance 500,000
    String accountId = createAccountWithBalance("500000.00");
    int threadCount = 10;
    BigDecimal withdrawAmount = new BigDecimal("100000.00");  // Total: 1,000,000 > balance

    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);
    CountDownLatch latch = new CountDownLatch(threadCount);

    // Act: fire all withdrawals simultaneously
    for (int i = 0; i < threadCount; i++) {
        executor.submit(() -> {
            try {
                testRestTemplate.postForEntity(
                    "/api/v1/accounts/" + accountId + "/withdraw",
                    Map.of("amount", "100000.00"), Object.class);
                successCount.incrementAndGet();
            } catch (Exception e) {
                failCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        });
    }
    latch.await(10, TimeUnit.SECONDS);

    // Assert
    BigDecimal finalBalance = getAccountBalance(accountId);
    assertThat(finalBalance).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    assertThat(successCount.get()).isEqualTo(5);  // Only 5 of 10 can succeed
    assertThat(finalBalance).isEqualByComparingTo("0.00");
}
```

**Expected:** Final balance = `0.00`. Never negative. Exactly 5 success + 5 failure responses.

---

## 6.2 TC-201 — Concurrent Transfers: No Lost Update

**Scenario:** Two threads simultaneously transfer FROM the same account to two different receivers. Total transfer = exactly the available balance.

```java
@Test
void transfer_concurrentFromSameAccount_noLostUpdate() throws InterruptedException {
    // Arrange: sender with 1,000,000; two receivers
    String senderId = createAccountWithBalance("1000000.00");
    String receiver1 = createAccountWithBalance("0.00");
    String receiver2 = createAccountWithBalance("0.00");

    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);

    Runnable transfer1 = () -> {
        ready.countDown();
        awaitUninterruptibly(start);
        doTransfer(senderId, receiver1, "500000.00", "key-t1");
    };
    Runnable transfer2 = () -> {
        ready.countDown();
        awaitUninterruptibly(start);
        doTransfer(senderId, receiver2, "500000.00", "key-t2");
    };

    new Thread(transfer1).start();
    new Thread(transfer2).start();
    ready.await();
    start.countDown();  // Release both threads simultaneously

    Thread.sleep(2000);

    // Assert: total money conserved
    BigDecimal senderFinal   = getAccountBalance(senderId);
    BigDecimal receiver1Final = getAccountBalance(receiver1);
    BigDecimal receiver2Final = getAccountBalance(receiver2);

    BigDecimal totalMoney = senderFinal.add(receiver1Final).add(receiver2Final);
    assertThat(totalMoney).isEqualByComparingTo("1000000.00");  // Money conserved
    assertThat(senderFinal).isGreaterThanOrEqualTo(BigDecimal.ZERO);
}
```

**Expected:** Total money across all accounts = `1,000,000.00` (conservation law). No negative balance.

---

## 6.3 TC-202 — Idempotency Under Concurrency: No Double Charge

**Scenario:** Same transfer request sent 5 times simultaneously with the same idempotency key.

```java
@Test
void transfer_sameIdempotencyKey_concurrentRequests_noDoubleCharge()
        throws InterruptedException {
    String senderId = createAccountWithBalance("1000000.00");
    String receiverId = createAccountWithBalance("0.00");
    String idempotencyKey = UUID.randomUUID().toString();

    int threadCount = 5;
    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    CountDownLatch latch = new CountDownLatch(threadCount);
    List<Integer> statusCodes = Collections.synchronizedList(new ArrayList<>());

    for (int i = 0; i < threadCount; i++) {
        executor.submit(() -> {
            int status = doTransferGetStatus(senderId, receiverId, "100000.00", idempotencyKey);
            statusCodes.add(status);
            latch.countDown();
        });
    }
    latch.await(10, TimeUnit.SECONDS);

    // Assert: only one transfer happened
    BigDecimal senderFinal = getAccountBalance(senderId);
    assertThat(senderFinal).isEqualByComparingTo("900000.00");  // Deducted exactly once

    BigDecimal receiverFinal = getAccountBalance(receiverId);
    assertThat(receiverFinal).isEqualByComparingTo("100000.00");  // Credited exactly once

    // All 5 calls returned either 201 (first) or 200 (replay)
    assertThat(statusCodes).allMatch(s -> s == 200 || s == 201);
}
```

**Expected:** Sender debited exactly `100,000` regardless of 5 simultaneous requests.

---
