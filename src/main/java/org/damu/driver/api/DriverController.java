package org.damu.driver.api;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.damu.driver.dto.DriverAvailabilityRequest;
import org.damu.driver.dto.DriverLocationUpdateRequest;
import org.damu.trip.dto.TripResponse;
import org.damu.trip.dto.TripStatusUpdateRequest;
import org.damu.driver.service.DriverOperationsService;
import org.damu.trip.service.TripService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/driver")
@Tag(name = "Driver", description = "Driver availability, location, and trip action APIs")
@Slf4j
@RequiredArgsConstructor
public class DriverController {
    private final DriverOperationsService driverOperationsService;
    private final TripService tripService;

    @PostMapping("/availability")
    @Operation(summary = "Update driver online/offline/busy availability")
    public ResponseEntity<Map<String, String>> availability(@Valid @RequestBody DriverAvailabilityRequest request) {
        log.info("driver availability update driverId={} availability={}", request.driverId(), request.availability());
        driverOperationsService.updateAvailability(request.driverId(), request.availability());
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    @PostMapping("/location")
    @Operation(summary = "Update driver live GPS location")
    public ResponseEntity<Map<String, String>> location(@Valid @RequestBody DriverLocationUpdateRequest request) {
        log.debug("driver location update driverId={} lat={} lng={}", request.driverId(), request.lat(), request.lng());
        driverOperationsService.updateLocation(request.driverId(), request.lat(), request.lng());
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    @PostMapping("/trips/{tripId}/accept/{driverId}")
    @Operation(summary = "Accept a trip for a driver")
    public TripResponse accept(@PathVariable UUID tripId, @PathVariable String driverId) {
        log.info("trip accept request tripId={} driverId={}", tripId, driverId);
        return TripResponse.from(tripService.acceptTrip(tripId, driverId));
    }

    @PostMapping("/trips/{tripId}/status")
    @Operation(summary = "Update trip status from driver app")
    public TripResponse updateStatus(@PathVariable UUID tripId, @Valid @RequestBody TripStatusUpdateRequest request) {
        log.info("trip status update tripId={} status={}", tripId, request.status());
        return TripResponse.from(tripService.updateStatus(tripId, request.status()));
    }

    @PostMapping("/trips/{tripId}/location")
    @Operation(summary = "Update driver location for a specific trip and refresh ETA")
    public ResponseEntity<Map<String, String>> updateTripLocation(@PathVariable UUID tripId, @Valid @RequestBody DriverLocationUpdateRequest request) {
        log.debug("trip location update tripId={} driverId={} lat={} lng={}", tripId, request.driverId(), request.lat(), request.lng());
        driverOperationsService.updateTripLocation(tripId, request.driverId(), request.lat(), request.lng());
        return ResponseEntity.ok(Map.of("status", "updated"));
    }
}
