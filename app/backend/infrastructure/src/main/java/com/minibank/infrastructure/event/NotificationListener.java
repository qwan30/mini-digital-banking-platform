package com.minibank.infrastructure.event;

import com.minibank.domain.transaction.TransferCompleted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

/**
 * In-process listener that logs simulated notifications when a transfer completes.
 *
 * <p>Uses {@link TransactionalEventListener} with {@link TransactionPhase#AFTER_COMMIT}
 * to ensure the notification is only triggered after the transfer DB transaction
 * has been committed successfully.</p>
 */
@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransferCompleted(TransferCompleted event) {
        log.info("NOTIFICATION: Transfer completed — transferId={} from={} to={} amount={} {} at={}",
            event.transferId(),
            event.senderAccountId(),
            event.receiverAccountId(),
            event.amount().toPlainString(),
            event.currency(),
            event.completedAt());
    }
}
