package org.damu.service;

import org.damu.domain.DriverAvailability;
import org.damu.model.Trip;
import org.damu.outbox.TripEventOutboxService;
import org.damu.realtime.TripRealtimeEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class DriverOperationsService {
    private final DriverPresenceService driverPresenceService;
    private final GeoLocationService geoLocationService;
    private final TripService tripService;
    private final EtaService etaService;
    private final TripEventOutboxService tripEventOutboxService;

    public DriverOperationsService(
            DriverPresenceService driverPresenceService,
            GeoLocationService geoLocationService,
            TripService tripService,
            EtaService etaService,
            TripEventOutboxService tripEventOutboxService
    ) {
        this.driverPresenceService = driverPresenceService;
        this.geoLocationService = geoLocationService;
        this.tripService = tripService;
        this.etaService = etaService;
        this.tripEventOutboxService = tripEventOutboxService;
    }

    public void updateAvailability(String driverId, DriverAvailability availability) {
        driverPresenceService.updateAvailability(driverId, availability);
    }

    public void updateLocation(String driverId, double lat, double lng) {
        geoLocationService.updateDriverLocation(driverId, lat, lng);
    }

    public void updateTripLocation(UUID tripId, String driverId, double lat, double lng) {
        updateLocation(driverId, lat, lng);
        Trip trip = tripService.getTrip(tripId);
        int etaSeconds = etaService.estimateSeconds(lat, lng, trip.getPickupLat(), trip.getPickupLng());
        tripService.updateEta(tripId, etaSeconds);
        tripEventOutboxService.enqueue(new TripRealtimeEvent(
                tripId,
                "trip.location",
                Instant.now(),
                Map.of("driverId", driverId, "lat", lat, "lng", lng, "etaSeconds", etaSeconds)
        ));
    }
}
