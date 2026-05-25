package org.damu.trip.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TripIdempotencyService {
    private static final Duration TTL = Duration.ofMinutes(15);
    private final StringRedisTemplate redisTemplate;

    public Optional<UUID> existingTrip(String idempotencyKey) {
        String val = redisTemplate.opsForValue().get(key(idempotencyKey));
        if (val == null || val.equals("IN_PROGRESS")) {
            return Optional.empty();
        }
        return Optional.of(UUID.fromString(val));
    }

    public boolean begin(String idempotencyKey) {
        Boolean ok = redisTemplate.opsForValue().setIfAbsent(key(idempotencyKey), "IN_PROGRESS", TTL);
        log.debug("idempotency begin key={} acquired={}", idempotencyKey, Boolean.TRUE.equals(ok));
        return Boolean.TRUE.equals(ok);
    }

    public void complete(String idempotencyKey, UUID tripId) {
        redisTemplate.opsForValue().set(key(idempotencyKey), tripId.toString(), TTL);
        log.debug("idempotency complete key={} tripId={}", idempotencyKey, tripId);
    }

    public void fail(String idempotencyKey) {
        redisTemplate.delete(key(idempotencyKey));
    }

    public void assertNoInflightConflict(String idempotencyKey) {
        String val = redisTemplate.opsForValue().get(key(idempotencyKey));
        if ("IN_PROGRESS".equals(val)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Idempotent request in progress");
        }
    }

    private String key(String idempotencyKey) {
        return "idempotency:trip:create:" + idempotencyKey;
    }
}
