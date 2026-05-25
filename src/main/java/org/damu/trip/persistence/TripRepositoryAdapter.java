package org.damu.trip.persistence;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.trip.domain.Trip;
import org.damu.trip.repository.TripRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Slf4j
@RequiredArgsConstructor
public class TripRepositoryAdapter implements TripRepository {
    private final TripJpaRepository tripJpaRepository;

    @Override
    public void save(Trip trip) {
        tripJpaRepository.save(toEntity(trip));
        log.debug("trip persisted tripId={} status={}", trip.getId(), trip.getStatus());
    }

    @Override
    public Optional<Trip> findById(UUID id) {
        return tripJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Trip> findRecent(int limit) {
        return tripJpaRepository.findTop100ByOrderByUpdatedAtDesc()
                .stream()
                .limit(Math.max(limit, 0))
                .map(this::toDomain)
                .toList();
    }

    private TripEntity toEntity(Trip trip) {
        TripEntity entity = new TripEntity();
        entity.setId(trip.getId());
        entity.setPatientId(trip.getPatientId());
        entity.setPickupLat(trip.getPickupLat());
        entity.setPickupLng(trip.getPickupLng());
        entity.setHospitalLat(trip.getHospitalLat());
        entity.setHospitalLng(trip.getHospitalLng());
        entity.setRequestedAt(trip.getRequestedAt());
        entity.setStatus(trip.getStatus());
        entity.setDriverId(trip.getDriverId());
        entity.setDriverLat(trip.getDriverLat());
        entity.setDriverLng(trip.getDriverLng());
        entity.setEtaSeconds(trip.getEtaSeconds());
        entity.setUpdatedAt(trip.getUpdatedAt());
        return entity;
    }

    private Trip toDomain(TripEntity entity) {
        return new Trip(
                entity.getId(),
                entity.getPatientId(),
                entity.getPickupLat(),
                entity.getPickupLng(),
                entity.getHospitalLat(),
                entity.getHospitalLng(),
                entity.getRequestedAt(),
                entity.getStatus(),
                entity.getDriverId(),
                entity.getDriverLat(),
                entity.getDriverLng(),
                entity.getEtaSeconds(),
                entity.getUpdatedAt()
        );
    }
}
