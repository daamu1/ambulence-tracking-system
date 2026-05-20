package org.damu.outbox;

import org.damu.realtime.TripRealtimeEvent;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TripEventOutboxService {
    private final InMemoryOutboxRepository outboxRepository;

    public TripEventOutboxService(InMemoryOutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    public void enqueue(TripRealtimeEvent event) {
        outboxRepository.save(new OutboxEvent(UUID.randomUUID(), event));
    }
}

