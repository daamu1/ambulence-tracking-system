package org.damu.trip.dto;

import jakarta.validation.constraints.NotNull;
import org.damu.trip.domain.TripStatus;

public record TripStatusUpdateRequest(@NotNull TripStatus status) {
}

