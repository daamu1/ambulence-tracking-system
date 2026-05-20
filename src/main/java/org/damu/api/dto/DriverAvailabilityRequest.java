package org.damu.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.damu.domain.DriverAvailability;

public record DriverAvailabilityRequest(
        @NotBlank String driverId,
        @NotNull DriverAvailability availability
) {
}

