package org.damu.trip.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TripJpaRepository extends JpaRepository<TripEntity, UUID> {
    List<TripEntity> findTop100ByOrderByUpdatedAtDesc();
}
