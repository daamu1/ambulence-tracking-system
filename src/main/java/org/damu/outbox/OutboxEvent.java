package org.damu.outbox;

import org.damu.realtime.TripRealtimeEvent;

import java.time.Instant;
import java.util.UUID;

public class OutboxEvent {
    private final UUID id;
    private final TripRealtimeEvent payload;
    private OutboxStatus status;
    private int attempts;
    private Instant nextAttemptAt;
    private String lastError;

    public OutboxEvent(UUID id, TripRealtimeEvent payload) {
        this.id = id;
        this.payload = payload;
        this.status = OutboxStatus.PENDING;
        this.attempts = 0;
        this.nextAttemptAt = Instant.now();
    }

    public UUID getId() { return id; }
    public TripRealtimeEvent getPayload() { return payload; }
    public OutboxStatus getStatus() { return status; }

    public Instant getNextAttemptAt() { return nextAttemptAt; }

    public void markPublished() {
        this.status = OutboxStatus.PUBLISHED;
        this.lastError = null;
    }

    public void markFailed(String error) {
        this.attempts += 1;
        this.lastError = error;
        this.status = attempts >= 10 ? OutboxStatus.FAILED : OutboxStatus.PENDING;
        long backoffSeconds = Math.min(60, (long) Math.pow(2, Math.min(attempts, 6)));
        this.nextAttemptAt = Instant.now().plusSeconds(backoffSeconds);
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }
}

