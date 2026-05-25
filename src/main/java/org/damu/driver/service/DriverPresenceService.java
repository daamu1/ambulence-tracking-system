package org.damu.driver.service;

import lombok.extern.slf4j.Slf4j;
import org.damu.driver.domain.DriverAvailability;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class DriverPresenceService {
    private final Map<String, DriverAvailability> availabilityByDriver = new ConcurrentHashMap<>();

    public void updateAvailability(String driverId, DriverAvailability availability) {
        availabilityByDriver.put(driverId, availability);
        log.debug("driver availability stored driverId={} availability={}", driverId, availability);
    }

    public boolean isOnline(String driverId) {
        return Optional.ofNullable(availabilityByDriver.get(driverId))
                .map(a -> a == DriverAvailability.ONLINE)
                .orElse(false);
    }
}
