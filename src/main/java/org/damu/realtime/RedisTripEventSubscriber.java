package org.damu.realtime;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class RedisTripEventSubscriber {
    private final ObjectMapper objectMapper;
    private final TripRealtimePublisher realtimePublisher;

    public void onMessage(String message) {
        try {
            TripRealtimeEvent event = objectMapper.readValue(message, TripRealtimeEvent.class);
            realtimePublisher.publish(event);
        } catch (Exception e) {
            log.error("failed to process redis trip event payload={}", message, e);
            throw new RuntimeException("Failed to process redis trip event", e);
        }
    }
}
