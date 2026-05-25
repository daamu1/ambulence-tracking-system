package org.damu.trip.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.driver.service.GeoLocationService;
import org.damu.trip.dto.CreateTripRequest;
import org.damu.trip.domain.TripStatus;
import org.damu.trip.domain.Trip;
import org.damu.outbox.TripEventOutboxService;
import org.damu.realtime.TripRealtimeEvent;
import org.damu.trip.repository.TripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TripService {
    private final TripRepository tripRepository;
    private final DispatchService dispatchService;
    private final GeoLocationService geoLocationService;
    private final TripEventOutboxService tripEventOutboxService;

    public Trip createTrip(CreateTripRequest request) {
        Trip trip = new Trip(UUID.randomUUID(), request.patientId(), request.pickupLat(), request.pickupLng(), request.hospitalLat(), request.hospitalLng());
        tripRepository.save(trip);
        log.info("trip created tripId={} patientId={}", trip.getId(), trip.getPatientId());
        tripEventOutboxService.enqueue(event(trip.getId(), "trip.requested", Map.of("status", trip.getStatus())));

        dispatchService.findNearestAvailableDriver(trip.getPickupLat(), trip.getPickupLng()).ifPresent(driverId -> {
            trip.assignDriver(driverId);
            tripRepository.save(trip);
            log.info("trip assigned tripId={} driverId={}", trip.getId(), driverId);
            tripEventOutboxService.enqueue(event(trip.getId(), "trip.assigned", Map.of("status", trip.getStatus(), "driverId", trip.getDriverId())));
        });
        return trip;
    }

    public Trip getTrip(UUID tripId) {
        Trip trip = tripRepository.findById(tripId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
        if (trip.getDriverId() != null) {
            geoLocationService.getDriverLocation(trip.getDriverId()).ifPresent(point -> {
                trip.updateDriverLocation(point.getY(), point.getX());
                tripRepository.save(trip);
                log.debug("trip location refreshed from redis tripId={} driverId={} lat={} lng={}", tripId, trip.getDriverId(), point.getY(), point.getX());
            });
        }
        return trip;
    }

    public Trip acceptTrip(UUID tripId, String driverId) {
        Trip trip = getTrip(tripId);
        trip.assignDriver(driverId);
        geoLocationService.getDriverLocation(driverId).ifPresent(point -> trip.updateDriverLocation(point.getY(), point.getX()));
        tripRepository.save(trip);
        log.info("trip accepted tripId={} driverId={}", tripId, driverId);
        tripEventOutboxService.enqueue(event(trip.getId(), "trip.assigned", Map.of("status", trip.getStatus(), "driverId", trip.getDriverId())));
        return trip;
    }

    public Trip updateStatus(UUID tripId, TripStatus status) {
        Trip trip = getTrip(tripId);
        trip.updateStatus(status);
        tripRepository.save(trip);
        log.info("trip status changed tripId={} status={}", tripId, status);
        tripEventOutboxService.enqueue(event(trip.getId(), "trip.status", Map.of("status", trip.getStatus())));
        return trip;
    }

    public void updateEta(UUID tripId, int etaSeconds) {
        Trip trip = getTrip(tripId);
        trip.updateEta(etaSeconds);
        tripRepository.save(trip);
        log.debug("trip eta updated tripId={} etaSeconds={}", tripId, etaSeconds);
        tripEventOutboxService.enqueue(event(trip.getId(), "trip.eta", Map.of("etaSeconds", trip.getEtaSeconds())));
    }

    public void updateDriverLocation(UUID tripId, double lat, double lng) {
        Trip trip = getTrip(tripId);
        trip.updateDriverLocation(lat, lng);
        tripRepository.save(trip);
        log.debug("trip driver location updated tripId={} lat={} lng={}", tripId, lat, lng);
    }

    private TripRealtimeEvent event(UUID tripId, String type, Map<String, Object> payload) {
        return new TripRealtimeEvent(tripId, type, Instant.now(), payload);
    }
}
