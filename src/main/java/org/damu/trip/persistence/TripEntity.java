package org.damu.trip.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.damu.trip.domain.TripStatus;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "trips")
@Getter
@Setter
@NoArgsConstructor
public class TripEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String patientId;

    @Column(nullable = false)
    private double pickupLat;

    @Column(nullable = false)
    private double pickupLng;

    @Column(nullable = false)
    private double hospitalLat;

    @Column(nullable = false)
    private double hospitalLng;

    @Column(nullable = false)
    private Instant requestedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripStatus status;

    private String driverId;
    private Double driverLat;
    private Double driverLng;
    private Integer etaSeconds;

    @Column(nullable = false)
    private Instant updatedAt;

}
