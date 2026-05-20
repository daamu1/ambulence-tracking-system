package org.damu.api;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.damu.api.dto.CreateTripRequest;
import org.damu.api.dto.TripResponse;
import org.damu.service.TripService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips")
@Tag(name = "Trips", description = "Patient trip request and retrieval APIs")
public class TripController {
    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @PostMapping
    @Operation(summary = "Request a new ambulance trip")
    public TripResponse createTrip(@Valid @RequestBody CreateTripRequest request) {
        return TripResponse.from(tripService.createTrip(request));
    }

    @GetMapping("/{tripId}")
    @Operation(summary = "Get trip details by trip ID")
    public TripResponse getTrip(@PathVariable UUID tripId) {
        return TripResponse.from(tripService.getTrip(tripId));
    }
}
