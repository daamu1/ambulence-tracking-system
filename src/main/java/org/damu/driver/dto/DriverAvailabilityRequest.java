package org.damu.driver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.damu.driver.domain.DriverAvailability;

public record DriverAvailabilityRequest(@NotBlank String driverId, @NotNull DriverAvailability availability) {
}

