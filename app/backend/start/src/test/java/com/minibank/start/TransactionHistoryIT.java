package com.minibank.start;

import com.minibank.application.transaction.DepositCommand;
import com.minibank.application.transaction.TransactionResponse;
import com.minibank.application.transaction.TransactionService;
import com.minibank.application.transaction.WithdrawCommand;
import com.minibank.application.transfer.TransferCommand;
import com.minibank.application.transfer.TransferService;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.CurrencyCode;
import com.minibank.domain.transaction.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * T1.7.1 / T1.7.2 — Paginated transaction history with filters.
 */
class TransactionHistoryIT extends AbstractIntegrationIT {

    @Autowired TransactionService transactionService;
    @Autowired TransferService transferService;
    @Autowired AccountRepository accountRepository;

    private UUID userId;
    private UUID accountId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        createUser(userId);
        accountRepository.save(Account.create(accountId, userId,
            "ACC-HIST-" + accountId.toString().substring(0, 8), CurrencyCode.VND));
    }

    @Test
    void historyReturnsPaginatedTransactionsNewestFirst() {
        // Create 5 deposits
        for (int i = 1; i <= 5; i++) {
            transactionService.deposit(new DepositCommand(
                accountId, userId, new BigDecimal(i * 100 + ".0000")));
        }

        // Page 0, size 3
        List<TransactionResponse> page0 = transactionService.history(
            accountId, userId, null, null, null, 0, 3);
        assertThat(page0).hasSize(3);

        // Page 1, size 3 (only 2 remaining)
        List<TransactionResponse> page1 = transactionService.history(
            accountId, userId, null, null, null, 1, 3);
        assertThat(page1).hasSize(2);

        // Newest first — page 0 first entry has highest amount
        assertThat(page0.get(0).amount()).isEqualByComparingTo(new BigDecimal("500.0000"));
    }

    @Test
    void historyFiltersByTransactionType() {
        // Deposit then withdraw
        transactionService.deposit(new DepositCommand(accountId, userId, new BigDecimal("1000.0000")));
        transactionService.withdraw(new WithdrawCommand(accountId, userId, new BigDecimal("200.0000")));
        transactionService.deposit(new DepositCommand(accountId, userId, new BigDecimal("50.0000")));

        List<TransactionResponse> deposits = transactionService.history(
            accountId, userId, TransactionType.DEPOSIT, null, null, 0, 20);
        assertThat(deposits).hasSize(2);
        assertThat(deposits).allSatisfy(tx ->
            assertThat(tx.type()).isEqualTo(TransactionType.DEPOSIT));

        List<TransactionResponse> withdrawals = transactionService.history(
            accountId, userId, TransactionType.WITHDRAW, null, null, 0, 20);
        assertThat(withdrawals).hasSize(1);
    }

    @Test
    void historyFiltersByDateRange() {
        Instant before = Instant.now();
        transactionService.deposit(new DepositCommand(accountId, userId, new BigDecimal("100.0000")));

        // Use a broad range covering the deposit
        List<TransactionResponse> inRange = transactionService.history(
            accountId, userId, null, before, Instant.now(), 0, 20);
        assertThat(inRange).isNotEmpty();

        // Use a future range — should be empty
        Instant future = Instant.now().plusSeconds(3600);
        List<TransactionResponse> futureRange = transactionService.history(
            accountId, userId, null, future, future.plusSeconds(3600), 0, 20);
        assertThat(futureRange).isEmpty();
    }

    @Test
    void historyShowsTransferDebitAndCreditEntries() {
        UUID receiverUserId = UUID.randomUUID();
        UUID receiverAccountId = UUID.randomUUID();
        createUser(receiverUserId);
        accountRepository.save(Account.create(receiverAccountId, receiverUserId,
            "ACC-HIST-R-" + receiverAccountId.toString().substring(0, 4), CurrencyCode.VND));

        transactionService.deposit(new DepositCommand(accountId, userId, new BigDecimal("1000.0000")));
        transferService.transfer(new TransferCommand(
            accountId, receiverAccountId, userId, new BigDecimal("300.0000"),
            "hist-transfer-" + UUID.randomUUID()));

        // Sender's history should include DEPOSIT and TRANSFER_DEBIT
        List<TransactionResponse> senderHistory = transactionService.history(
            accountId, userId, null, null, null, 0, 20);
        assertThat(senderHistory).hasSizeGreaterThanOrEqualTo(2);
        assertThat(senderHistory).anyMatch(tx -> tx.type() == TransactionType.TRANSFER_DEBIT);

        // Receiver's history should include TRANSFER_CREDIT
        List<TransactionResponse> receiverHistory = transactionService.history(
            receiverAccountId, receiverUserId, null, null, null, 0, 20);
        assertThat(receiverHistory).anyMatch(tx -> tx.type() == TransactionType.TRANSFER_CREDIT);
    }
}
