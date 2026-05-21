package org.damu.outbox;

import lombok.extern.slf4j.Slf4j;
import org.damu.realtime.TripRealtimeEvent;
import org.damu.realtime.TripRealtimePublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class TripEventOutboxService {
    private final InMemoryOutboxRepository outboxRepository;
    private final TripRealtimePublisher tripRealtimePublisher;
    private final boolean directPublishEnabled;

    public TripEventOutboxService(
            InMemoryOutboxRepository outboxRepository,
            TripRealtimePublisher tripRealtimePublisher,
            @Value("${app.realtime.direct-publish-enabled:true}") boolean directPublishEnabled
    ) {
        this.outboxRepository = outboxRepository;
        this.tripRealtimePublisher = tripRealtimePublisher;
        this.directPublishEnabled = directPublishEnabled;
    }

    public void enqueue(TripRealtimeEvent event) {
        if (directPublishEnabled) {
            tripRealtimePublisher.publish(event);
        }
        outboxRepository.save(new OutboxEvent(UUID.randomUUID(), event));
        log.debug("outbox enqueued type={} tripId={}", event.type(), event.tripId());
    }
}
