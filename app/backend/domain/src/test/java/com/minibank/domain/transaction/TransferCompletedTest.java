package com.minibank.domain.transaction;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * T1.8.1 — TransferCompleted domain event construction tests.
 */
class TransferCompletedTest {

    @Test
    void validEventCreation() {
        UUID transferId = UUID.randomUUID();
        UUID sender = UUID.randomUUID();
        UUID receiver = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("100.00");
        Instant now = Instant.now();

        TransferCompleted event = new TransferCompleted(
            transferId, sender, receiver, amount, "VND", now);

        assertThat(event.transferId()).isEqualTo(transferId);
        assertThat(event.senderAccountId()).isEqualTo(sender);
        assertThat(event.receiverAccountId()).isEqualTo(receiver);
        assertThat(event.amount()).isEqualByComparingTo(amount);
        assertThat(event.currency()).isEqualTo("VND");
        assertThat(event.completedAt()).isEqualTo(now);
    }

    @Test
    void rejectsNullTransferId() {
        assertThatThrownBy(() -> new TransferCompleted(
            null, UUID.randomUUID(), UUID.randomUUID(),
            BigDecimal.ONE, "VND", Instant.now()))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsZeroAmount() {
        assertThatThrownBy(() -> new TransferCompleted(
            UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
            BigDecimal.ZERO, "VND", Instant.now()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNegativeAmount() {
        assertThatThrownBy(() -> new TransferCompleted(
            UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
            new BigDecimal("-10"), "VND", Instant.now()))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
