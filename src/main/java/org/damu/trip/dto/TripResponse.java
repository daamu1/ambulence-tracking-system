package org.damu.trip.dto;

import org.damu.trip.domain.TripStatus;
import org.damu.trip.domain.Trip;

import java.time.Instant;
import java.util.UUID;

public record TripResponse(
        UUID tripId,
        String patientId,
        String driverId,
        Double driverLat,
        Double driverLng,
        TripStatus status,
        Integer etaSeconds,
        double pickupLat,
        double pickupLng,
        double hospitalLat,
        double hospitalLng,
        Instant requestedAt,
        Instant updatedAt
) {
    public static TripResponse from(Trip trip) {
        return new TripResponse(
                trip.getId(),
                trip.getPatientId(),
                trip.getDriverId(),
                trip.getDriverLat(),
                trip.getDriverLng(),
                trip.getStatus(),
                trip.getEtaSeconds(),
                trip.getPickupLat(),
                trip.getPickupLng(),
                trip.getHospitalLat(),
                trip.getHospitalLng(),
                trip.getRequestedAt(),
                trip.getUpdatedAt()
        );
    }
}
