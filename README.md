# backend

The backend of [gtfs-platform](https://gitlab.com/groups/m4teusz-korzeniowski/gtfs-platform): `gtfs-api`, a REST API for public transit data. Consumes GTFS static feeds (stops, routes, schedules) and GTFS-RT real-time feeds (trip updates, vehicle positions, alerts). Reference implementation uses Łódź, Poland open data, but the architecture is
city-agnostic — switching cities requires only configuration changes.

## Stack

| Layer      | Technology                                |
|------------|-------------------------------------------|
| Language   | Java 25, virtual threads                  |
| Framework  | Spring Boot 4.0.6                         |
| Build      | Gradle multi-project, Kotlin DSL          |
| Modularity | Spring Modulith, ArchUnit                 |
| Database   | PostgreSQL + Flyway migrations            |
| DB access  | jOOQ (generated DSL, no JPA)              |
| Cache      | Caffeine (in-process)                     |
| RT parsing | gtfs-realtime-bindings (Protocol Buffers) |
| Tests      | Spock (Groovy), Testcontainers            |

---

## Project Structure

```
root
├── build-logic                # Gradle convention plugins
├── gradle/libs.versions.toml  # All dependency and plugin versions
├── gtfs-db                    # Flyway migrations + generated jOOQ DSL
└── app                        # Spring Boot application, packaged by feature
```

`app` is a modular monolith. Each package under `korzeniowski.mateusz.dev.app` is a Spring Modulith module:

| Module       | Responsibility                                                     |
|--------------|--------------------------------------------------------------------|
| `stop`       | Stops API                                                          |
| `route`      | Routes API                                                         |
| `departure`  | Departures API, active service resolution                          |
| `realtime`   | GTFS-RT parsing and refresh                                        |
| `gtfsimport` | GTFS static download, parsing, bulk load, import scheduler         |
| `feed`       | HTTP download of GTFS feeds                                        |
| `cache`      | Caffeine caches and cache warming                                  |
| `shared`     | Exceptions, paging, sorting, Spring config, API error handling     |

A module's base package is its API; `domain` holds framework-free records exposed to other modules; `web`,
`persistence` and other sub-packages are internal. `ArchitectureSpec` fails the build on module cycles, on access to
another module's internals and on framework dependencies in `domain` packages.

---

## Local Setup

### Prerequisites

- Java 25
- PostgreSQL (running locally or via container)
- A GTFS feed accessible over HTTP (Łódź defaults are in `application-dev.yaml`)

### Database

Helper scripts manage the PostgreSQL container (Docker required):

```bash
devtools/scripts/start-db.sh   # create and start (idempotent)
devtools/scripts/stop-db.sh    # stop (data is preserved)
```

This starts `postgres:17-alpine` on port `5432` with the credentials already matching `application-dev.yaml`. Flyway
migrations run on startup — no manual schema setup needed.

### Configuration

All environment-specific configs live in `application-dev.yaml`. The following properties must be set for the `dev`
profile:

| Property                                   | Description                                                           |
|--------------------------------------------|-----------------------------------------------------------------------|
| `spring.datasource.url`                    | PostgreSQL JDBC URL, e.g. `jdbc:postgresql://localhost:5432/gtfs`     |
| `spring.datasource.username`               | DB user                                                               |
| `spring.datasource.password`               | DB password                                                           |
| `gtfs.client.base-url`                     | Base URL of the GTFS feed provider                                    |
| `gtfs.client.feeds.static-path`            | Path to the GTFS static ZIP on the provider                           |
| `gtfs.client.feeds.trip-updates-path`      | Path to `trip_updates.bin`                                            |
| `gtfs.client.feeds.vehicle-positions-path` | Path to `vehicle_positions.bin`                                       |
| `gtfs.client.feeds.alerts-path`            | Path to `alerts.bin`                                                  |
| `gtfs.import.cron`                         | Cron expression for static feed polling                               |

Sensitive values (password) should be supplied via environment variables rather than committed to`application-dev.yaml`.

### Running

```bash
./gradlew :app:bootRun --args='--spring.profiles.active=dev'
```

On the first startup, the application will import the GTFS static feed and warm the cache before serving requests.
Subsequent startups only re-import if the feed has changed (ETag / Last-Modified check).

---

## API Explorer

Swagger UI is available at [`/swagger-ui.html`](http://localhost:8080/swagger-ui.html) when the application is running.
The OpenAPI spec is served at `/v3/api-docs`.

![docs/images/swagger.png](docs/images/swagger.png)

---

## REST Endpoints

Base path: `/`

All error responses follow RFC 7807 Problem Details format.

---

### Stops

#### `GET /stops`

Returns a paginated list of all stops, with optional filtering and sorting.

**Query parameters:**

| Parameter | Type             | Default | Description                           |
|-----------|------------------|---------|---------------------------------------|
| `name`    | string           | —       | Partial, case-insensitive name filter |
| `sortBy`  | `NAME` \| `CODE` | `NAME`  | Sort field                            |
| `sortDir` | `ASC` \| `DESC`  | `ASC`   | Sort direction                        |
| `page`    | int              | `0`     | Zero-based page index                 |
| `size`    | int              | `20`    | Page size                             |

**Response:** `PageResponse<StopResponse>`

```json
{
  "content": [
    {
      "id": "string",
      "code": "string",
      "name": "string"
    }
  ],
  "page": 0,
  "size": 20,
  "total": 1234
}
```

---

#### `GET /stops/{id}`

Returns full details for a single stop, including its coordinates and the routes that serve it.

**Path parameters:**

| Parameter | Description  |
|-----------|--------------|
| `id`      | GTFS stop ID |

**Response:** `StopDetailsResponse`

```json
{
  "id": "string",
  "code": "string",
  "name": "string",
  "latitude": 51.7592,
  "longitude": 19.4560,
  "routes": [
    "1",
    "55A",
    "88"
  ]
}
```

Returns `404` if the stop ID is not found in cache.

---

### Routes

#### `GET /routes`

Returns all routes, sorted by type then by short name (natural sort order).

**Query parameters:**

| Parameter   | Type   | Description                            |
|-------------|--------|----------------------------------------|
| `shortName` | string | Exact match filter, e.g. `55A`         |
| `type`      | int    | GTFS route type: `0` = Tram, `3` = Bus |

**Response:** `List<RouteResponse>`

```json
[
  {
    "id": "string",
    "shortName": "55A",
    "type": "BUS"
  }
]
```

---

### Departures

#### `GET /stops/{stopId}/departures`

Returns scheduled departures for a stop on a given service date, optionally filtered by route.

**Path parameters:**

| Parameter | Description  |
|-----------|--------------|
| `stopId`  | GTFS stop ID |

**Query parameters:**

| Parameter   | Type         | Default              | Description                                                                                        |
|-------------|--------------|----------------------|----------------------------------------------------------------------------------------------------|
| `date`      | `yyyy-MM-dd` | Current service date | If omitted, uses today; if the current time is before 04:00, uses yesterday (previous service day) |
| `shortName` | string       | —                    | Filter by exact route short name                                                                   |
| `routeType` | int          | —                    | Filter by route type: `0` = Tram, `3` = Bus                                                        |

**Response:** `List<DepartureResponse>`, sorted by departure time

```json
[
  {
    "tripId": "string",
    "routeShortName": "55A",
    "routeType": "BUS",
    "headsign": "Retkinia",
    "departureTime": "25:15:00"
  }
]
```

`departureTime` may exceed `24:00:00` for trips that run past midnight on the same service day.

Returns `404` if `stopId` is not found.

---

## Schedulers

### GTFS Static Import — `GtfsImportScheduler`

Cron-based, configured via `gtfs.import.cron` (dev default: every 2 minutes).

On each tick:

1. Issues a conditional HTTP GET to the static feed URL (sends ETag / Last-Modified headers from the previous response).
2. If the server returns `304 Not Modified`, does nothing.
3. If the feed has changed, downloads the ZIP, parses all GTFS files, writes to PostgreSQL inside a transaction, then
   warms the cache.

The import is idempotent — running it multiple times with an unchanged feed has no effect on the database or cache.

---

## Cache

Backed by Caffeine. Two categories:

### Startup caches — warmed after every feed import

These hold all stops and routes in memory. Invalidated and reloaded whenever a new GTFS static feed is imported.

| Cache               | Key       | Value                                                             |
|---------------------|-----------|-------------------------------------------------------------------|
| `stopCache`         | `StopId`  | `Stop`                                                            |
| `routeCache`        | `RouteId` | `Route`                                                           |
| `stopRouteIdsCache` | `StopId`  | `List<RouteId>` (used to resolve route details from `routeCache`) |

No TTL — entries live until the next feed import triggers invalidation.

### Short-TTL caches — populated on demand

| Cache                 | Key                   | Value                       | TTL       |
|-----------------------|-----------------------|-----------------------------|-----------|
| `departuresCache`     | `(StopId, LocalDate)` | `List<Departure>`           | 5 minutes |
| `activeServicesCache` | `LocalDate`           | `Set<String>` (service IDs) | 6 hours   |

On a cache miss, the repository queries PostgreSQL and stores the result. After TTL expiry the next request repopulates
from the DB.

Controllers never hit the database directly — all reads go through the cache layer.
