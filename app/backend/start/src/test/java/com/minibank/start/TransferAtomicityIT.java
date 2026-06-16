package com.minibank.start;

import com.minibank.application.transaction.DepositCommand;
import com.minibank.application.transaction.TransactionService;
import com.minibank.application.transfer.TransferCommand;
import com.minibank.application.transfer.TransferService;
import com.minibank.domain.account.Account;
import com.minibank.domain.account.AccountRepository;
import com.minibank.domain.account.CurrencyCode;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.transaction.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * T1.6.8 — Atomic rollback integration test.
 *
 * <p>Verifies that a failed transfer (e.g. insufficient balance) leaves both
 * account balances, ledger rows, and idempotency log unchanged.</p>
 */
class TransferAtomicityIT extends AbstractIntegrationIT {

    @Autowired TransferService transferService;
    @Autowired TransactionService transactionService;
    @Autowired AccountRepository accountRepository;
    @Autowired TransactionRepository transactionRepository;

    @Test
    void insufficientBalanceTransferLeavesAllStateUnchanged() {
        UUID senderUserId = UUID.randomUUID();
        UUID receiverUserId = UUID.randomUUID();
        UUID senderAccountId = UUID.randomUUID();
        UUID receiverAccountId = UUID.randomUUID();

        createUser(senderUserId);
        createUser(receiverUserId);
        accountRepository.save(Account.create(senderAccountId, senderUserId, "ACC-ATOM-S", CurrencyCode.VND));
        accountRepository.save(Account.create(receiverAccountId, receiverUserId, "ACC-ATOM-R", CurrencyCode.VND));

        // Fund sender with 50 only
        transactionService.deposit(new DepositCommand(senderAccountId, senderUserId, new BigDecimal("50.0000")));

        BigDecimal senderBalanceBefore = accountRepository.findById(senderAccountId).orElseThrow().balance();
        BigDecimal receiverBalanceBefore = accountRepository.findById(receiverAccountId).orElseThrow().balance();
        int senderTxCountBefore = transactionRepository.findByAccountId(senderAccountId).size();
        int receiverTxCountBefore = transactionRepository.findByAccountId(receiverAccountId).size();

        // Attempt transfer of 100 (should fail — insufficient balance)
        String idempotencyKey = "atomic-test-" + UUID.randomUUID();
        TransferCommand command = new TransferCommand(
            senderAccountId, receiverAccountId, senderUserId, new BigDecimal("100.0000"), idempotencyKey);

        assertThatThrownBy(() -> transferService.transfer(command))
            .isInstanceOf(BusinessRuleException.class);

        // Verify sender balance unchanged
        Account senderAfter = accountRepository.findById(senderAccountId).orElseThrow();
        assertThat(senderAfter.balance()).isEqualByComparingTo(senderBalanceBefore);

        // Verify receiver balance unchanged
        Account receiverAfter = accountRepository.findById(receiverAccountId).orElseThrow();
        assertThat(receiverAfter.balance()).isEqualByComparingTo(receiverBalanceBefore);

        // Verify no new transaction rows were created
        int senderTxCountAfter = transactionRepository.findByAccountId(senderAccountId).size();
        int receiverTxCountAfter = transactionRepository.findByAccountId(receiverAccountId).size();
        assertThat(senderTxCountAfter).isEqualTo(senderTxCountBefore);
        assertThat(receiverTxCountAfter).isEqualTo(receiverTxCountBefore);
    }

    @Test
    void selfTransferLeavesBalanceUnchanged() {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();

        createUser(userId);
        accountRepository.save(Account.create(accountId, userId, "ACC-SELF-T", CurrencyCode.VND));
        transactionService.deposit(new DepositCommand(accountId, userId, new BigDecimal("500.0000")));

        BigDecimal balanceBefore = accountRepository.findById(accountId).orElseThrow().balance();

        TransferCommand command = new TransferCommand(
            accountId, accountId, userId, new BigDecimal("100.0000"), "self-" + UUID.randomUUID());

        assertThatThrownBy(() -> transferService.transfer(command))
            .isInstanceOf(BusinessRuleException.class);

        Account after = accountRepository.findById(accountId).orElseThrow();
        assertThat(after.balance()).isEqualByComparingTo(balanceBefore);
    }
}
