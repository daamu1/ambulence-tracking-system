package org.damu.outbox;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryOutboxRepository {
    private final Map<UUID, OutboxEvent> store = new ConcurrentHashMap<>();

    public void save(OutboxEvent event) {
        store.put(event.getId(), event);
    }

    public List<OutboxEvent> findDuePending(int limit) {
        Instant now = Instant.now();
        return store.values().stream()
                .filter(e -> e.getStatus() == OutboxStatus.PENDING)
                .filter(e -> !e.getNextAttemptAt().isAfter(now))
                .sorted(Comparator.comparing(OutboxEvent::getNextAttemptAt))
                .limit(limit)
                .toList();
    }
}

