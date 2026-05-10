# CLAUDE.md

Public transit app consuming GTFS (static) and GTFS-RT (realtime) feeds. Java 25 + Spring Boot 4 backend, mobile frontend (out of scope).

**Reference implementation:** Łódź, Poland open data feeds.
**Design goal:** City-agnostic architecture. GTFS provider is configurable; switching from Łódź to Warsaw (or any GTFS-compliant city) requires only configuration changes, not code changes.

For module-level details see `docs/` directory.

---

## Stack

- **Language:** Java 25 (LTS), virtual threads enabled
- **Framework:** Spring Boot 4.x
- **Build:** Gradle multi-project (Kotlin DSL) with Version Catalog (`gradle/libs.versions.toml`)
- **Database:** PostgreSQL + Flyway migrations
- **DB access:** jOOQ — generated DSL from Flyway migration scripts, no JPA
- **Cache:** Caffeine (in-process)
- **RT parsing:** `gtfs-realtime-bindings` (Protocol Buffers)
- **Tests:** Spock (Groovy), Testcontainers; test data via shared Test Fixtures
- **Boilerplate reduction:** Lombok (`compileOnly`, zero runtime footprint)

---

## Module Structure

```
root
├── app               # Entry point, controllers, Spring config
├── service           # Business logic
├── domain            # Pure domain model — no framework dependencies
├── infrastructure    # jOOQ repos, Flyway, cache wiring
├── external-service  # GTFS static import + GTFS-RT feed polling
└── common            # Shared DTOs, exceptions, utils
```

**Dependency rules** (strictly enforced via Gradle):
- `domain` → nothing internal
- `common` → nothing internal
- `infrastructure` → `domain`, `common`
- `external-service` → `domain`, `common`
- `service` → `domain`, `infrastructure`, `external-service`, `common`
- `app` → `service`, `common` only

---

## Gradle Build Conventions

- `gradle/libs.versions.toml` — single source of truth for all dependency versions and aliases.
  Module `build.gradle.kts` files reference aliases only (e.g. `libs.jooq`, `libs.spring.boot.starter.web`),
  never hardcoded version strings.
- Root `build.gradle.kts` — shared config applied to all subprojects: Java 25 toolchain,
  common test setup, shared plugins (e.g. `jacoco`).
- Each module `build.gradle.kts` declares only what that module actually needs.

---

## Core Architectural Decisions

**Domain is framework-free.** No Spring, no jOOQ, no Jackson in `domain`. Testable
without application context.

**No JPA.** jOOQ only. GTFS is relational and query-heavy; ORM abstractions hurt here.
jOOQ DSL is generated from the live schema produced by Flyway migration scripts.

**Cache is the read path.** Static GTFS data is warmed into Caffeine on startup from
PostgreSQL. Controllers never query the DB directly at runtime — always via cache.
RT data (delays, positions) is refreshed by a background scheduler into a separate
short-TTL cache partition.

**Controllers are thin.** Validate input → call one service method → return DTO.
No business logic in `app`.

**Schedulers are dumb.** All `@Scheduled` tasks live in `external-service`, fetch and
push data, return void. Business logic stays in `service`.

**Structured concurrency for RT feeds.** Three GTFS-RT feeds are fetched in parallel
using `StructuredTaskScope.ShutdownOnFailure`.

---

## City-Agnostic Design

**GTFS feeds are external configurations, not hardcoded assumptions.**

- Feed URLs (static zip, RT endpoints) live in `application-{profile}.yaml`, not in code.
- Domain model (`Stop`, `Trip`, `Route`) is GTFS-spec-compliant, not Łódź-specific.
- No city names in package structure, class names, or database schema.
- Switching cities = change config (feed URLs), re-import static GTFS, restart schedulers.

## Domain Conventions

- Records for all immutable value objects and domain entities.
- Typed ID wrappers (`StopId`, `TripId`, `RouteId`) — never raw `String` as identifiers.
- Package root: `korzeniowski.mateusz.dev.<module>.<feature>`

---

## Lombok Conventions

- Lombok is available in Spring modules only (`app`, `service`, `infrastructure`, `external-service`). Not available in `domain` or `common`.
- `@RequiredArgsConstructor` — preferred over explicit constructor boilerplate in Spring beans.
- **Never** use `@Data`, `@Value`, or `@Builder` on domain objects — use records instead.
- `@Getter` / `@Setter` only on mutable Spring-managed beans (e.g. `@ConfigurationProperties` classes that cannot be records).

---

## Configuration Conventions

- `application.yaml` — environment-agnostic defaults only. No datasource's, no environment-specific values, no secrets.
- `application-{profile}.yaml` — all environment-specific config. Profiles: `dev`, `test`, `prod`.
- Datasources (PostgreSQL URL, credentials) are configured per-profile only, never in base `application.yaml`.
- Secrets and credentials are never committed. Use environment variables or external secret stores.

---

## Testing Conventions

- **Spock** for all tests (unit plus integration). Groovy spec files in `src/test/groovy`.
- **Test Fixtures** (`java-test-fixtures` Gradle plugin) per module for shared test data.
  Fixtures contain pre-built domain objects and jOOQ records; never duplicated across specs.
- **Testcontainers** for integration tests that hit PostgreSQL.
- Unit tests must not start in a Spring context.

---

## Data Sources (Łódź GTFS)

| Feed                    | Format      | Update cadence        |
|-------------------------|-------------|-----------------------|
| Static GTFS             | zip (~5 MB) | Daily                 |
| `trip_updates.bin`      | Protobuf RT | Polled every ~15–30 s |
| `vehicle_positions.bin` | Protobuf RT | Polled every ~15–30 s |
| `alerts.bin`            | Protobuf RT | Polled every ~15–30 s |

---

## Agent Constraints

- NEVER execute git commands (commit, push, pull)
- NEVER run builds, tests, or CLI commands (gradle, java, etc.)
- NEVER run linters or formatters

---

## Out of Scope (for now)
Authentication, frontend, Docker, push notifications, historical analytics.
