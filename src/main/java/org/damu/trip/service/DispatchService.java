package org.damu.trip.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.driver.service.DriverPresenceService;
import org.damu.driver.service.GeoLocationService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class DispatchService {
    private final GeoLocationService geoLocationService;
    private final DriverPresenceService driverPresenceService;

    public Optional<String> findNearestAvailableDriver(double lat, double lng) {
        double[] searchRadiiKm = {2, 5, 10};
        for (double radiusKm : searchRadiiKm) {
            Optional<String> nearest = geoLocationService.findNearestDriver(lat, lng, radiusKm)
                    .filter(driverPresenceService::isOnline);
            if (nearest.isPresent()) {
                log.debug("nearest available driver found driverId={} radiusKm={}", nearest.get(), radiusKm);
                return nearest;
            }
        }
        log.debug("no available driver found lat={} lng={}", lat, lng);
        return Optional.empty();
    }
}
