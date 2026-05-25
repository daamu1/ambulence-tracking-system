package org.damu.driver.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DriverLocationUpdateRequest(@NotBlank String driverId, @NotNull @Min(-90) @Max(90) Double lat,
                                          @NotNull @Min(-180) @Max(180) Double lng, @NotNull Long timestampEpochMs) {
}

