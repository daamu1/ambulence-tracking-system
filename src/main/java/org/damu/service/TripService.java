package org.damu.service;

import org.damu.api.dto.CreateTripRequest;
import org.damu.domain.TripStatus;
import org.damu.model.Trip;
import org.damu.outbox.TripEventOutboxService;
import org.damu.realtime.TripRealtimeEvent;
import org.damu.repository.InMemoryTripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class TripService {
    private final InMemoryTripRepository tripRepository;
    private final DispatchService dispatchService;
    private final TripEventOutboxService tripEventOutboxService;

    public TripService(
            InMemoryTripRepository tripRepository,
            DispatchService dispatchService,
            TripEventOutboxService tripEventOutboxService
    ) {
        this.tripRepository = tripRepository;
        this.dispatchService = dispatchService;
        this.tripEventOutboxService = tripEventOutboxService;
    }

    public Trip createTrip(CreateTripRequest request) {
        Trip trip = new Trip(
                UUID.randomUUID(),
                request.patientId(),
                request.pickupLat(),
                request.pickupLng(),
                request.hospitalLat(),
                request.hospitalLng()
        );
        tripRepository.save(trip);
        tripEventOutboxService.enqueue(event(trip.getId(), "trip.requested", Map.of("status", trip.getStatus())));

        dispatchService.findNearestAvailableDriver(trip.getPickupLat(), trip.getPickupLng())
                .ifPresent(driverId -> {
                    trip.assignDriver(driverId);
                    tripRepository.save(trip);
                    tripEventOutboxService.enqueue(event(trip.getId(), "trip.assigned", Map.of(
                            "status", trip.getStatus(),
                            "driverId", trip.getDriverId()
                    )));
                });
        return trip;
    }

    public Trip getTrip(UUID tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    }

    public Trip acceptTrip(UUID tripId, String driverId) {
        Trip trip = getTrip(tripId);
        trip.assignDriver(driverId);
        tripRepository.save(trip);
        tripEventOutboxService.enqueue(event(trip.getId(), "trip.assigned", Map.of(
                "status", trip.getStatus(),
                "driverId", trip.getDriverId()
        )));
        return trip;
    }

    public Trip updateStatus(UUID tripId, TripStatus status) {
        Trip trip = getTrip(tripId);
        trip.updateStatus(status);
        tripRepository.save(trip);
        tripEventOutboxService.enqueue(event(trip.getId(), "trip.status", Map.of("status", trip.getStatus())));
        return trip;
    }

    public void updateEta(UUID tripId, int etaSeconds) {
        Trip trip = getTrip(tripId);
        trip.updateEta(etaSeconds);
        tripRepository.save(trip);
        tripEventOutboxService.enqueue(event(trip.getId(), "trip.eta", Map.of("etaSeconds", trip.getEtaSeconds())));
    }

    private TripRealtimeEvent event(UUID tripId, String type, Map<String, Object> payload) {
        return new TripRealtimeEvent(tripId, type, Instant.now(), payload);
    }
}
