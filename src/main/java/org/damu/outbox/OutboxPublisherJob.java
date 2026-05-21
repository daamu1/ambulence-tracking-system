package org.damu.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.config.RabbitTopologyConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class OutboxPublisherJob {
    private final InMemoryOutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 1000)
    public void publishDueEvents() {
        for (OutboxEvent event : outboxRepository.findDuePending(100)) {
            try {
                rabbitTemplate.convertAndSend(RabbitTopologyConfig.TRIP_EVENTS_EXCHANGE, RabbitTopologyConfig.TRIP_EVENTS_ROUTING_KEY, event.getPayload());
                event.markPublished();
                log.debug("outbox event published outboxId={} tripId={} type={}", event.getId(), event.getPayload().tripId(), event.getPayload().type());
            } catch (Exception ex) {
                event.markFailed(ex.getMessage());
                log.error("outbox publish failed outboxId={}", event.getId(), ex);
            }
        }
    }
}
