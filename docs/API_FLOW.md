# Ambulance Tracking API Flow

## 1. Scope of Current Implementation

This repository currently implements a real-time backend slice with:

- Trip creation and retrieval
- Driver availability updates
- Driver location updates
- Trip accept and status updates
- Redis GEO nearest-driver lookup
- WebSocket trip event publishing

Persistence for trips is currently in-memory (`InMemoryTripRepository`), so data resets on restart.

## 2. Base URLs

- REST base: `http://localhost:8080/api/v1`
- WebSocket endpoint: `ws://localhost:8080/ws`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 3. End-to-End Request Flow

1. Patient requests ambulance (`POST /trips`)
2. Backend stores trip (in-memory) with status `REQUESTED`
3. Backend tries nearest online driver lookup via Redis GEO:
   - key: `ambulances:available`
   - radii: `2km -> 5km -> 10km`
4. If driver found, trip becomes `ASSIGNED`
5. Real-time events are published to `/topic/trips/{tripId}`
6. Driver sends location updates (`/driver/location` or `/driver/trips/{tripId}/location`)
7. Backend recalculates ETA and publishes `trip.location` and `trip.eta`
8. Driver updates status (`/driver/trips/{tripId}/status`) until `COMPLETED`

## 4. REST API Reference

### 4.1 Create Trip

- `POST /api/v1/trips`
- Request:

```json
{
  "patientId": "patient-123",
  "pickupLat": 12.9716,
  "pickupLng": 77.5946,
  "hospitalLat": 12.9279,
  "hospitalLng": 77.6271
}
```

- Response: `200 OK`

```json
{
  "tripId": "9ecb8d77-3dcf-4daf-bb6b-6b9a95e70cd8",
  "patientId": "patient-123",
  "driverId": "driver-44",
  "status": "ASSIGNED",
  "etaSeconds": null,
  "pickupLat": 12.9716,
  "pickupLng": 77.5946,
  "hospitalLat": 12.9279,
  "hospitalLng": 77.6271,
  "requestedAt": "2026-05-20T14:10:00Z",
  "updatedAt": "2026-05-20T14:10:01Z"
}
```

### 4.2 Get Trip

- `GET /api/v1/trips/{tripId}`
- Response: `TripResponse`

### 4.3 Driver Availability

- `POST /api/v1/driver/availability`

```json
{
  "driverId": "driver-44",
  "availability": "ONLINE"
}
```

### 4.4 Driver Location (global)

- `POST /api/v1/driver/location`

```json
{
  "driverId": "driver-44",
  "lat": 12.9718,
  "lng": 77.595,
  "timestampEpochMs": 1770000000000
}
```

### 4.5 Driver Accept Trip

- `POST /api/v1/driver/trips/{tripId}/accept/{driverId}`

### 4.6 Driver Update Trip Status

- `POST /api/v1/driver/trips/{tripId}/status`

```json
{
  "status": "PATIENT_ONBOARD"
}
```

Allowed statuses:
- `ASSIGNED`
- `REACHED_PICKUP`
- `PATIENT_ONBOARD`
- `REACHED_HOSPITAL`
- `COMPLETED`
- `CANCELLED`

### 4.7 Driver Update Trip Location + ETA

- `POST /api/v1/driver/trips/{tripId}/location`

```json
{
  "driverId": "driver-44",
  "lat": 12.9705,
  "lng": 77.6001,
  "timestampEpochMs": 1770000005000
}
```

## 5. WebSocket Events

Subscribe client to:

- `/topic/trips/{tripId}`

Event envelope:

```json
{
  "tripId": "9ecb8d77-3dcf-4daf-bb6b-6b9a95e70cd8",
  "type": "trip.location",
  "timestamp": "2026-05-20T14:11:20Z",
  "payload": {
    "driverId": "driver-44",
    "lat": 12.9705,
    "lng": 77.6001,
    "etaSeconds": 420
  }
}
```

Current event types:
- `trip.requested`
- `trip.assigned`
- `trip.status`
- `trip.eta`
- `trip.location`

## 6. Local Run

1. Start infra + app:

```bash
docker compose up --build
```

2. Open Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

3. Optional quick sequence:
   - Set driver online
   - Push driver location
   - Create trip
   - Subscribe to trip topic and update trip location/status

## 7. Current Gaps (Next Steps)

- Replace in-memory trip repo with MySQL/JPA entities
- Add JWT auth and role-based authorization
- Add RabbitMQ async eventing (outbox + retry + DLQ)
- Move from simple broker to distributed WS fanout
- Add request idempotency and rate limiting

