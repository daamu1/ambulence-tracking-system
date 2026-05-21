package org.damu.model;

import org.damu.domain.TripStatus;

import java.time.Instant;
import java.util.UUID;

public class Trip {
    private final UUID id;
    private final String patientId;
    private final double pickupLat;
    private final double pickupLng;
    private final double hospitalLat;
    private final double hospitalLng;
    private final Instant requestedAt;
    private TripStatus status;
    private String driverId;
    private Double driverLat;
    private Double driverLng;
    private Integer etaSeconds;
    private Instant updatedAt;

    public Trip(UUID id, String patientId, double pickupLat, double pickupLng, double hospitalLat, double hospitalLng) {
        this(id, patientId, pickupLat, pickupLng, hospitalLat, hospitalLng, Instant.now(), TripStatus.REQUESTED, null, null, null, null, Instant.now());
    }

    public Trip(UUID id, String patientId, double pickupLat, double pickupLng, double hospitalLat, double hospitalLng, Instant requestedAt, TripStatus status, String driverId, Double driverLat, Double driverLng, Integer etaSeconds, Instant updatedAt) {
        this.id = id;
        this.patientId = patientId;
        this.pickupLat = pickupLat;
        this.pickupLng = pickupLng;
        this.hospitalLat = hospitalLat;
        this.hospitalLng = hospitalLng;
        this.requestedAt = requestedAt;
        this.status = status;
        this.driverId = driverId;
        this.driverLat = driverLat;
        this.driverLng = driverLng;
        this.etaSeconds = etaSeconds;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public double getPickupLat() {
        return pickupLat;
    }

    public double getPickupLng() {
        return pickupLng;
    }

    public double getHospitalLat() {
        return hospitalLat;
    }

    public double getHospitalLng() {
        return hospitalLng;
    }

    public TripStatus getStatus() {
        return status;
    }

    public String getDriverId() {
        return driverId;
    }

    public Integer getEtaSeconds() {
        return etaSeconds;
    }

    public Double getDriverLat() {
        return driverLat;
    }

    public Double getDriverLng() {
        return driverLng;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void assignDriver(String driverId) {
        this.driverId = driverId;
        this.status = TripStatus.ASSIGNED;
        this.updatedAt = Instant.now();
    }

    public void updateStatus(TripStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void updateEta(Integer etaSeconds) {
        this.etaSeconds = etaSeconds;
        this.updatedAt = Instant.now();
    }

    public void updateDriverLocation(Double driverLat, Double driverLng) {
        this.driverLat = driverLat;
        this.driverLng = driverLng;
        this.updatedAt = Instant.now();
    }
}
