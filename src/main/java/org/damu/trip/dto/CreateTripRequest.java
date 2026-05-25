package org.damu.trip.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTripRequest(@NotBlank String patientId, @NotNull @Min(-90) @Max(90) Double pickupLat,
                                @NotNull @Min(-180) @Max(180) Double pickupLng,
                                @NotNull @Min(-90) @Max(90) Double hospitalLat,
                                @NotNull @Min(-180) @Max(180) Double hospitalLng) {
}

