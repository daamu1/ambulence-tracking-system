package org.damu.outbox;

import org.damu.config.RabbitTopologyConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxPublisherJob {
    private final InMemoryOutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisherJob(InMemoryOutboxRepository outboxRepository, RabbitTemplate rabbitTemplate) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelay = 1000)
    public void publishDueEvents() {
        for (OutboxEvent event : outboxRepository.findDuePending(100)) {
            try {
                rabbitTemplate.convertAndSend(
                        RabbitTopologyConfig.TRIP_EVENTS_EXCHANGE,
                        RabbitTopologyConfig.TRIP_EVENTS_ROUTING_KEY,
                        event.getPayload()
                );
                event.markPublished();
            } catch (Exception ex) {
                event.markFailed(ex.getMessage());
            }
        }
    }
}

