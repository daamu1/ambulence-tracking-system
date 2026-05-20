package org.damu.repository;

import org.damu.model.Trip;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryTripRepository {
    private final Map<UUID, Trip> store = new ConcurrentHashMap<>();

    public void save(Trip trip) {
        store.put(trip.getId(), trip);
    }

    public Optional<Trip> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }
}

