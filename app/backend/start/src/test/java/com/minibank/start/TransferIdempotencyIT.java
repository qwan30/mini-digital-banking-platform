package com.minibank.start;

import com.minibank.application.transaction.DepositCommand;
import com.minibank.application.transaction.TransactionService;
import com.minibank.application.transfer.TransferCommand;
import com.minibank.application.transfer.TransferResponse;
import com.minibank.application.transfer.TransferService;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.CurrencyCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * T1.6.6 — Idempotency replay integration test.
 *
 * <p>Ensures that the same idempotency key and request returns the same transfer ID
 * and debits the sender only once.</p>
 */
class TransferIdempotencyIT extends AbstractIntegrationIT {

    @Autowired TransferService transferService;
    @Autowired TransactionService transactionService;
    @Autowired AccountRepository accountRepository;

    @Test
    void duplicateIdempotencyKeyReturnsSameResponseAndDebitsOnce() {
        // Setup: two users with accounts
        UUID senderUserId = UUID.randomUUID();
        UUID receiverUserId = UUID.randomUUID();
        UUID senderAccountId = UUID.randomUUID();
        UUID receiverAccountId = UUID.randomUUID();

        createUser(senderUserId);
        createUser(receiverUserId);
        accountRepository.save(Account.create(senderAccountId, senderUserId, "ACC-IDEMP-S", CurrencyCode.VND));
        accountRepository.save(Account.create(receiverAccountId, receiverUserId, "ACC-IDEMP-R", CurrencyCode.VND));

        // Fund sender
        transactionService.deposit(new DepositCommand(senderAccountId, senderUserId, new BigDecimal("1000.0000")));

        String idempotencyKey = "transfer-idemp-" + UUID.randomUUID();
        BigDecimal amount = new BigDecimal("200.0000");

        // First transfer
        TransferCommand command = new TransferCommand(
            senderAccountId, receiverAccountId, senderUserId, amount, idempotencyKey);
        TransferResponse first = transferService.transfer(command);

        // Replay same request
        TransferResponse replay = transferService.transfer(command);

        // Assert same transfer ID returned
        assertThat(replay.transferId()).isEqualTo(first.transferId());

        // Assert sender debited only once (1000 - 200 = 800)
        Account sender = accountRepository.findById(senderAccountId).orElseThrow();
        assertThat(sender.balance()).isEqualByComparingTo(new BigDecimal("800.0000"));

        // Assert receiver credited only once (0 + 200 = 200)
        Account receiver = accountRepository.findById(receiverAccountId).orElseThrow();
        assertThat(receiver.balance()).isEqualByComparingTo(new BigDecimal("200.0000"));
    }
}
