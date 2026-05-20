package org.damu.service;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DispatchService {
    private final GeoLocationService geoLocationService;
    private final DriverPresenceService driverPresenceService;

    public DispatchService(GeoLocationService geoLocationService, DriverPresenceService driverPresenceService) {
        this.geoLocationService = geoLocationService;
        this.driverPresenceService = driverPresenceService;
    }

    public Optional<String> findNearestAvailableDriver(double lat, double lng) {
        double[] searchRadiiKm = {2, 5, 10};
        for (double radiusKm : searchRadiiKm) {
            Optional<String> nearest = geoLocationService.findNearestDriver(lat, lng, radiusKm)
                    .filter(driverPresenceService::isOnline);
            if (nearest.isPresent()) {
                return nearest;
            }
        }
        return Optional.empty();
    }
}

