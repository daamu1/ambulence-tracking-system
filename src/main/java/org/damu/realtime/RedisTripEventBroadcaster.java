package org.damu.realtime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.config.RedisPubSubConfig;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class RedisTripEventBroadcaster {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public void broadcast(TripRealtimeEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            redisTemplate.convertAndSend(RedisPubSubConfig.TRIP_BROADCAST_CHANNEL, payload);
            log.debug("redis trip event broadcasted tripId={} type={}", event.tripId(), event.type());
        } catch (JsonProcessingException e) {
            log.error("failed to serialize trip event tripId={} type={}", event.tripId(), event.type(), e);
            throw new RuntimeException("Failed to serialize trip event", e);
        }
    }
}
