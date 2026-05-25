package org.damu.driver.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class GeoLocationService {
    private static final String AVAILABLE_AMBULANCE_KEY = "ambulances:available";
    private final StringRedisTemplate redisTemplate;

    public void updateDriverLocation(String driverId, double lat, double lng) {
        redisTemplate.opsForGeo().add(AVAILABLE_AMBULANCE_KEY, new Point(lng, lat), driverId);
        log.debug("redis geo updated driverId={} lat={} lng={}", driverId, lat, lng);
    }

    public Optional<String> findNearestDriver(double lat, double lng, double radiusKm) {
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redisTemplate.opsForGeo().radius(AVAILABLE_AMBULANCE_KEY, new Circle(new Point(lng, lat), new Distance(radiusKm, Metrics.KILOMETERS)));
        if (results == null) {
            return Optional.empty();
        }
        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> content = results.getContent();
        return content.isEmpty() ? Optional.empty() : Optional.of(content.get(0).getContent().getName());
    }

    public Optional<Point> getDriverLocation(String driverId) {
        List<Point> points = redisTemplate.opsForGeo().position(AVAILABLE_AMBULANCE_KEY, driverId);
        if (points == null || points.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(points.get(0));
    }
}
