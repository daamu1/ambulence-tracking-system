package org.damu.driver.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.driver.domain.DriverAvailability;
import org.damu.outbox.TripEventOutboxService;
import org.damu.realtime.TripRealtimeEvent;
import org.damu.trip.domain.Trip;
import org.damu.trip.service.TripService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class DriverOperationsService {
    private final DriverPresenceService driverPresenceService;
    private final GeoLocationService geoLocationService;
    private final TripService tripService;
    private final EtaService etaService;
    private final TripEventOutboxService tripEventOutboxService;

    public void updateAvailability(String driverId, DriverAvailability availability) {
        log.debug("updateAvailability driverId={} availability={}", driverId, availability);
        driverPresenceService.updateAvailability(driverId, availability);
    }

    public void updateLocation(String driverId, double lat, double lng) {
        log.debug("updateLocation driverId={} lat={} lng={}", driverId, lat, lng);
        geoLocationService.updateDriverLocation(driverId, lat, lng);
    }

    public void updateTripLocation(UUID tripId, String driverId, double lat, double lng) {
        updateLocation(driverId, lat, lng);
        tripService.updateDriverLocation(tripId, lat, lng);
        Trip trip = tripService.getTrip(tripId);
        int etaSeconds = etaService.estimateSeconds(lat, lng, trip.getPickupLat(), trip.getPickupLng());
        tripService.updateEta(tripId, etaSeconds);
        log.debug("updateTripLocation tripId={} driverId={} etaSeconds={}", tripId, driverId, etaSeconds);
        tripEventOutboxService.enqueue(new TripRealtimeEvent(tripId, "trip.location", Instant.now(), Map.of("driverId", driverId, "lat", lat, "lng", lng, "etaSeconds", etaSeconds)));
    }
}
