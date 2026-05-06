package com.minibank.infrastructure.event;

import com.minibank.domain.shared.event.EventPublisher;
import com.minibank.domain.transaction.TransferCompleted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Spring-based {@link EventPublisher} adapter that publishes domain events
 * through Spring's {@link ApplicationEventPublisher}.
 *
 * <p>In-process listeners receive these events synchronously within the
 * same transaction unless {@code @TransactionalEventListener} is used.</p>
 */
@Component
public class SpringEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(SpringEventPublisher.class);

    private final ApplicationEventPublisher springPublisher;

    public SpringEventPublisher(ApplicationEventPublisher springPublisher) {
        this.springPublisher = springPublisher;
    }

    @Override
    public void publish(TransferCompleted event) {
        log.debug("Publishing TransferCompleted event transferId={}", event.transferId());
        springPublisher.publishEvent(event);
    }
}
