package org.damu.realtime;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record TripRealtimeEvent(
        UUID tripId,
        String type,
        Instant timestamp,
        Map<String, Object> payload
) {
}

