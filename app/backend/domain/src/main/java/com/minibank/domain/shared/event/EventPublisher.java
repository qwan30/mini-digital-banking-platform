package com.minibank.domain.shared.event;

import com.minibank.domain.transaction.TransferCompleted;

/**
 * Domain port for publishing domain events.
 *
 * <p>Application services publish through this port; infrastructure
 * provides the concrete adapter (Spring events, Kafka, etc.).</p>
 */
public interface EventPublisher {

    /**
     * Publish a transfer completed event after the DB commit.
     *
     * @param event the transfer completed domain event
     */
    void publish(TransferCompleted event);
}
