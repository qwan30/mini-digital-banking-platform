package com.minibank.infrastructure.event;

import com.minibank.domain.shared.event.EventPublisher;
import com.minibank.domain.transaction.TransferCompleted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Kafka-based {@link EventPublisher} that publishes transfer events to a Kafka topic.
 *
 * <p>Disabled by default; enable with {@code app.kafka.enabled=true}. When disabled,
 * the {@link SpringEventPublisher} handles all event publishing in-process.</p>
 *
 * <p>Kafka publish failures are swallowed and logged — they must never roll back
 * a successful transfer (per FR-042).</p>
 */
@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class KafkaEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisher.class);

    @Override
    public void publish(TransferCompleted event) {
        try {
            // Placeholder: In Phase 2, this will use KafkaTemplate to publish to "transfer-events" topic.
            // For Phase 1, this bean is disabled by default.
            log.info("KafkaEventPublisher: Would publish TransferCompleted event transferId={} to Kafka",
                event.transferId());
        } catch (Exception e) {
            // Kafka failure must NEVER propagate — swallow and log warning
            log.warn("Kafka publish failed for transferId={}: {}", event.transferId(), e.getMessage());
        }
    }
}
