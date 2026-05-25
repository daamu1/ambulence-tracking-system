package org.damu.trip.repository;

import org.damu.trip.domain.Trip;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface TripRepository {
    void save(Trip trip);

    Optional<Trip> findById(UUID id);

    List<Trip> findRecent(int limit);
}
