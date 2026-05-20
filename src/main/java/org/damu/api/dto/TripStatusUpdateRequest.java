package org.damu.api.dto;

import jakarta.validation.constraints.NotNull;
import org.damu.domain.TripStatus;

public record TripStatusUpdateRequest(
        @NotNull TripStatus status
) {
}

