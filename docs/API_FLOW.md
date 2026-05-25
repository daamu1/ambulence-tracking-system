# Ambulance Tracking App Flow

## 1. Current Scope

This Spring Boot backend implements the core ambulance dispatch flow:

- Patient trip creation and lookup
- Optional trip-create idempotency with the `Idempotency-Key` header
- Driver availability and location updates
- Redis GEO nearest-driver lookup
- Driver trip accept, status updates, live location updates, and ETA refresh
- JPA/MySQL trip persistence
- In-memory outbox for trip realtime events
- RabbitMQ event publishing and consumer retry
- Redis pub/sub fanout for multi-instance websocket delivery
- STOMP websocket publishing for trip updates
- Global driver availability and location realtime events
- Basic dashboard and websocket monitor pages
- Redis-backed per-client-IP rate limiting

Trip state is persisted with JPA through `TripRepositoryAdapter` and `TripJpaRepository`. Driver availability is currently process-local memory, driver coordinates are stored in Redis GEO, and outbox records are currently process-local memory.

## 2. Runtime Surfaces

- REST base: `http://localhost:8080/api/v1`
- STOMP websocket endpoint: `ws://localhost:8080/ws`
- Dashboard: `http://localhost:8080/dashboard`
- Websocket monitor: `http://localhost:8080/ws-monitor.html`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- RabbitMQ management UI: `http://localhost:15672`

## 3. Main Components

- `TripController`: patient trip create and lookup APIs.
- `DriverController`: driver availability, location, accept, trip status, and trip-location APIs.
- `TripService`: trip lifecycle, persistence, assignment, status, ETA, and event enqueueing.
- `DispatchService`: nearest available driver search using Redis GEO plus in-memory availability.
- `DriverOperationsService`: driver presence/location commands and trip location plus ETA workflow.
- `TripIdempotencyService`: Redis-backed create-trip idempotency with a 15-minute TTL.
- `TripEventOutboxService`: writes realtime events to the in-memory outbox. Direct local websocket publishing is configurable but disabled by default, so normal delivery is RabbitMQ -> Redis pub/sub -> websocket.
- `OutboxPublisherJob`: scheduled publisher that sends pending outbox events to RabbitMQ every second.
- `TripRealtimeEventConsumer`: consumes RabbitMQ trip events and broadcasts them to Redis pub/sub.
- `RedisTripEventSubscriber`: receives Redis pub/sub messages and publishes them to local websocket subscribers.
- `RateLimitFilter`: Redis-backed request-per-minute limiter.

## 4. End-to-End Trip Creation Flow

1. Patient calls `POST /api/v1/trips`.
2. If `Idempotency-Key` is present, Redis key `idempotency:trip:create:{key}` is checked:
   - Existing completed key returns the stored trip.
   - `IN_PROGRESS` key returns `409 Conflict`.
   - New key is locked for the current request.
3. `TripService` creates a new `Trip` with status `REQUESTED`.
4. Trip is saved to MySQL through JPA.
5. A `trip.requested` event is enqueued.
6. `DispatchService` searches Redis GEO key `ambulances:available` for a nearby online driver using radii `2km`, `5km`, then `10km`.
7. If an online driver is found, the trip is assigned, saved with status `ASSIGNED`, and a `trip.assigned` event is enqueued.
8. If idempotency is active, Redis stores the created trip ID for 15 minutes.
9. The API returns a `TripResponse`.

## 5. Driver Location and ETA Flow

1. Driver calls `POST /api/v1/driver/trips/{tripId}/location`.
2. The driver location is written to Redis GEO key `ambulances:available`.
3. The trip driver's latest latitude/longitude is saved to MySQL.
4. ETA is calculated by `EtaService` from the driver's current position to the trip pickup point.
5. The trip ETA is saved to MySQL.
6. `trip.eta` and `trip.location` events are enqueued for realtime delivery.

The global driver availability endpoint emits `driver.availability`. The global driver location endpoint, `POST /api/v1/driver/location`, updates Redis GEO and emits `driver.location`. It does not update a specific trip or calculate ETA.

## 6. Realtime Event Flow

Every trip event is represented as `TripRealtimeEvent`:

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

Default realtime path:

1. Service code calls `TripEventOutboxService.enqueue(event)`.
2. With the default `app.realtime.direct-publish-enabled=false`, no websocket message is sent directly from the service layer.
3. The event is also saved as a pending in-memory outbox record.
4. `OutboxPublisherJob` runs every second and publishes pending records to RabbitMQ exchange `trip.events.exchange` with routing key `trip.events`.
5. Queue `trip.realtime.q` receives the message.
6. `TripRealtimeEventConsumer` consumes the RabbitMQ message and broadcasts it to Redis pub/sub channel `trip.realtime.broadcast`.
7. Each app instance with Redis pub/sub enabled receives the message through `RedisTripEventSubscriber`.
8. The event is published to websocket topics:
   - `/topic/events`
   - `/topic/trips`
   - `/topic/trips/{tripId}`
   - `/topic/drivers`
   - `/topic/drivers/{driverId}`

If `APP_REALTIME_DIRECT_PUBLISH_ENABLED=true`, service code also publishes directly to local websocket subscribers before the outbox event reaches RabbitMQ. Keep it disabled when RabbitMQ should be the only websocket delivery path.

Current event types:

- `trip.requested`
- `trip.assigned`
- `trip.status`
- `trip.eta`
- `trip.location`
- `driver.availability`
- `driver.location`

## 7. REST API Reference

### 7.1 Create Trip

- `POST /api/v1/trips`
- Optional header: `Idempotency-Key: <client-generated-key>`

```json
{
  "patientId": "patient-123",
  "pickupLat": 12.9716,
  "pickupLng": 77.5946,
  "hospitalLat": 12.9279,
  "hospitalLng": 77.6271
}
```

### 7.2 Get Trip

- `GET /api/v1/trips/{tripId}`

If the trip has a driver, the service refreshes the driver's latest Redis GEO position into the trip response before returning it.

### 7.3 Driver Availability

- `POST /api/v1/driver/availability`

```json
{
  "driverId": "driver-44",
  "availability": "ONLINE"
}
```

Supported values are `ONLINE`, `OFFLINE`, and `BUSY`.

### 7.4 Driver Location

- `POST /api/v1/driver/location`

```json
{
  "driverId": "driver-44",
  "lat": 12.9718,
  "lng": 77.595,
  "timestampEpochMs": 1770000000000
}
```

### 7.5 Driver Accept Trip

- `POST /api/v1/driver/trips/{tripId}/accept/{driverId}`

Assigns the driver to the trip, refreshes the driver's Redis GEO location if available, saves the trip, and emits `trip.assigned`.

### 7.6 Driver Update Trip Status

- `POST /api/v1/driver/trips/{tripId}/status`

```json
{
  "status": "PATIENT_ONBOARD"
}
```

Supported trip statuses:

- `REQUESTED`
- `ASSIGNED`
- `REACHED_PICKUP`
- `PATIENT_ONBOARD`
- `REACHED_HOSPITAL`
- `COMPLETED`
- `CANCELLED`

### 7.7 Driver Update Trip Location and ETA

- `POST /api/v1/driver/trips/{tripId}/location`

```json
{
  "driverId": "driver-44",
  "lat": 12.9705,
  "lng": 77.6001,
  "timestampEpochMs": 1770000005000
}
```

## 8. Rate Limiting

All non-exempt HTTP requests pass through `RateLimitFilter`.

- Default limit: `120` requests per minute per client IP.
- Redis key pattern: `rate-limit:{clientIp}:{minuteBucket}`.
- Exempt paths: `/actuator`, `/swagger-ui`, `/v3/api-docs`, `/ws`, and `/ws-monitor.html`.
- Exceeded limit response: `429 Too Many Requests`.

## 9. Configuration

Important environment-backed properties:

- `SERVER_PORT`, default `8080`
- `REDIS_HOST`, default `localhost`
- `REDIS_PORT`, default `6379`
- `RABBITMQ_HOST`, default `localhost`
- `RABBITMQ_PORT`, default `5672`
- `RABBITMQ_USER`, default `guest`
- `RABBITMQ_PASSWORD`, default `guest`
- `MYSQL_URL`, default `jdbc:mysql://localhost:3306/ambulence_tracking`
- `MYSQL_USER`, default `root`
- `MYSQL_PASSWORD`
- `JPA_DDL_AUTO`, default `update`
- `APP_RATE_LIMIT_RPM`, default `120`
- `APP_REALTIME_REDIS_PUBSUB_ENABLED`, default `true`
- `APP_REALTIME_RABBIT_CONSUMER_ENABLED`, default `true`
- `APP_REALTIME_DIRECT_PUBLISH_ENABLED`, default `false`

## 10. Local Run

Start Redis and RabbitMQ:

```bash
docker compose up -d
```

Start MySQL separately and ensure the configured database exists:

```sql
CREATE DATABASE ambulence_tracking;
```

Run the app:

```bash
./gradlew bootRun
```

Useful local pages:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Dashboard: `http://localhost:8080/dashboard`
- Websocket monitor: `http://localhost:8080/ws-monitor.html`
- RabbitMQ UI: `http://localhost:15672`

## 11. Current Gaps

- Driver availability is still in process memory, so it does not survive restarts or share state across app instances.
- Outbox storage is still in process memory, so pending events do not survive restarts.
- There is no JWT authentication or role-based authorization yet.
- Docker Compose starts Redis and RabbitMQ only; MySQL must be supplied separately.
- The realtime path can duplicate websocket events if direct publish is manually enabled together with async fanout.
