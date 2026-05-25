package org.damu.trip.api;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.trip.dto.CreateTripRequest;
import org.damu.trip.dto.TripResponse;
import org.damu.trip.service.TripIdempotencyService;
import org.damu.trip.service.TripService;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips")
@Tag(name = "Trips", description = "Patient trip request and retrieval APIs")
@Slf4j
@RequiredArgsConstructor
public class TripController {
    private final TripService tripService;
    private final TripIdempotencyService tripIdempotencyService;

    @PostMapping
    @Operation(summary = "Request a new ambulance trip")
    public TripResponse createTrip(@Valid @RequestBody CreateTripRequest request, @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        log.info("createTrip request received patientId={} hasIdempotencyKey={}", request.patientId(), StringUtils.hasText(idempotencyKey));
        if (!StringUtils.hasText(idempotencyKey)) {
            return TripResponse.from(tripService.createTrip(request));
        }
        return tripIdempotencyService.existingTrip(idempotencyKey).map(tripService::getTrip).map(TripResponse::from).orElseGet(() -> createNewIdempotentTrip(request, idempotencyKey));
    }

    private TripResponse createNewIdempotentTrip(CreateTripRequest request, String idempotencyKey) {
        tripIdempotencyService.assertNoInflightConflict(idempotencyKey);
        if (!tripIdempotencyService.begin(idempotencyKey)) {
            log.warn("idempotency lock acquisition failed for key={}", idempotencyKey);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Unable to acquire idempotency lock");
        }
        try {
            TripResponse response = TripResponse.from(tripService.createTrip(request));
            tripIdempotencyService.complete(idempotencyKey, response.tripId());
            log.info("idempotent trip created tripId={} key={}", response.tripId(), idempotencyKey);
            return response;
        } catch (RuntimeException ex) {
            tripIdempotencyService.fail(idempotencyKey);
            log.error("idempotent trip create failed key={}", idempotencyKey, ex);
            throw ex;
        }
    }

    @GetMapping("/{tripId}")
    @Operation(summary = "Get trip details by trip ID")
    public TripResponse getTrip(@PathVariable UUID tripId) {
        log.debug("getTrip request tripId={}", tripId);
        return TripResponse.from(tripService.getTrip(tripId));
    }
}
