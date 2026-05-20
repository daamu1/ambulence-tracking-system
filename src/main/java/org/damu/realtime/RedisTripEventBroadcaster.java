package org.damu.realtime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.damu.config.RedisPubSubConfig;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisTripEventBroadcaster {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisTripEventBroadcaster(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void broadcast(TripRealtimeEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            redisTemplate.convertAndSend(RedisPubSubConfig.TRIP_BROADCAST_CHANNEL, payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize trip event", e);
        }
    }
}

