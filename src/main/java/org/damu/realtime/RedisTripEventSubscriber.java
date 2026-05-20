package org.damu.realtime;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class RedisTripEventSubscriber {
    private final ObjectMapper objectMapper;
    private final TripRealtimePublisher realtimePublisher;

    public RedisTripEventSubscriber(ObjectMapper objectMapper, TripRealtimePublisher realtimePublisher) {
        this.objectMapper = objectMapper;
        this.realtimePublisher = realtimePublisher;
    }

    public void onMessage(String message) {
        try {
            TripRealtimeEvent event = objectMapper.readValue(message, TripRealtimeEvent.class);
            realtimePublisher.publish(event);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process redis trip event", e);
        }
    }
}

