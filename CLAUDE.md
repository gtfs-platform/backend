# CLAUDE.md

Public transit app consuming GTFS (static) and GTFS-RT (realtime) feeds. Java 25 + Spring Boot 4 backend, mobile frontend (out of scope).

**Design goal:** City-agnostic — switching cities requires only config changes, not code changes.

For feature-level details see `docs/`.

---

## Stack

- **Language:** Java 25 (LTS), virtual threads enabled
- **Framework:** Spring Boot 4.x
- **Build:** Gradle multi-project (Kotlin DSL) + inline Version Catalog (`settings.gradle.kts`)
- **Database:** PostgreSQL + Flyway migrations
- **DB access:** jOOQ (generated DSL from Flyway migrations, no JPA)
- **Cache:** Caffeine (in-process)
- **RT parsing:** `gtfs-realtime-bindings` (Protocol Buffers)
- **Tests:** Spock (Groovy), Testcontainers, shared Test Fixtures
- **Boilerplate:** Lombok (`compileOnly`)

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

- `domain` → `common`
- `common` → nothing internal
- `infrastructure` → `domain`, `common`
- `external-service` → `domain`, `common`
- `service` → `domain`, `infrastructure`, `external-service`, `common`
- `app` → `service`, `common` only

---

## Core Architectural Decisions

**Domain is framework-free.** No Spring, no jOOQ, no Jackson in `domain`.

**No JPA.** jOOQ only. Generated DSL from the live Flyway schema.

**Cache is the read path.** GTFS data warmed into Caffeine on startup. Controllers never hit the DB at runtime — always via cache. RT data refreshed by a background scheduler into a short-TTL cache partition.

**Controllers are thin.** Validate input → call one service method → return DTO.

**Schedulers are dumb.** Each `@Scheduled` task lives in the module whose service it triggers — never in `app`. The task itself only calls one method and returns; all logic stays in the service being called.

**Structured concurrency for RT feeds.** Three GTFS-RT feeds fetched in parallel using `StructuredTaskScope.ShutdownOnFailure`.

**DB stores raw GTFS only.** No domain aggregates in the DB. Repositories map raw rows to domain types; Caffeine holds the aggregates the API serves.

---

## Cache Strategy

Caffeine holds two categories of entries:

**Startup** — loaded after every feed import, invalidated when a new feed replaces the old one:
- `stops` — all `Stop` domain objects, keyed by `StopId`
- `routes` — all `Route` domain objects, keyed by `RouteId`

**Lazy** — populated on the first request, short TTL, queried from DB on miss:
- `departures:{stopId}:{date}` — departure list for a stop on a given date

---

## Request Flow

```
Controller → Query object (validated HTTP params)
           → Service (domain logic, e.g. active service_ids for date)
           → Filter object (DB query conditions)
           → Repository (jOOQ) → Domain objects
           → Caffeine cache
           → Service → DTO response
```

`StopId`, `RouteId`, `TripId` wrappers are used in domain and service layers — they prevent accidental argument swapping in multi-ID method signatures.

---

## Domain Conventions

- Records for all immutable value objects and domain entities.
- Typed ID wrappers (`StopId`, `TripId`, `RouteId`) — never raw `String` as identifiers.
- Package root: `korzeniowski.mateusz.dev.<module>.<feature>`

---

## Lombok Conventions

- Lombok in Spring modules only (`app`, `service`, `infrastructure`, `external-service`). Not in `domain` or `common`.
- `@RequiredArgsConstructor` — preferred constructor injection.
- Never `@Data`, `@Value`, `@Builder` on domain objects — use records.
- `@Getter`/`@Setter` only on mutable `@ConfigurationProperties` beans.

---

## Gradle Conventions

- `settings.gradle.kts` inline version catalog — single source of truth for all versions and aliases. Never hardcode versions in `build.gradle.kts`.
- Each module declares only its own direct dependencies.

---

## Configuration Conventions

- `application.yaml` — environment-agnostic defaults only. No datasource's, no secrets.
- `application-{profile}.yaml` — all environment-specific config. Profiles: `dev`, `test`, `prod`.
- Secrets never committed — use environment variables.

---

## Testing Conventions

### Source Layout

Each module has three source sets:
- `src/main/` — production code
- `src/test/groovy/` — Spock specs
- `src/testFixtures/groovy/` — shared fixtures (pre-built domain objects, factory methods, constants)

`app` additionally reserves `src/integrationTest/groovy/` for future Spring context tests (not yet active).

### Spec Placement and Naming

- Every spec lives in the **same package** as the class under test.
- Spec classes are named `<ClassName>Spec`.
- The class under test is assigned to a field named `underTest` annotated with `@Subject`.
- Feature method names are full English sentences: `def "should return stop when id is valid"`.

### Unit Tests

- No Spring context — no `@SpringBootTest`, no `@SpringRunner`.
- Use Spock's native `Mock()`, `Stub()`, `Spy()` — never Mockito.
- No I/O, no filesystem, no network.

### testFixtures

- Contain pre-built domain objects, factory methods, and constants reused across specs.
- No test logic, no assertions, no Spock lifecycle methods (`setup`, `cleanup`, etc.).
- Shared across modules via the `java-test-fixtures` Gradle plugin.
- Fixture classes are named `<ClassName>TestFixtures` (plural).
- For immutable records: expose `static final` constants named `ENTITY_1`, `ENTITY_2`, etc. (e.g. `AGENCY_1`, `STOP_TIME_2`). Records have no mutable state, so constants are safe to share across tests.
- For mutable objects: use factory methods with `tap` to return fresh instances per call.
- Descriptive suffix constants are allowed for special scenarios: `DOWNLOADED_FILE_WITHOUT_CACHING_HEADERS`.

### Spring Integration Tests (`app` module only)

- Testcontainers for PostgreSQL. Full Spring context via `@SpringBootTest`.
- Live in `src/integrationTest/groovy/` under the `app` module.
- TC container managed by Spring via `TestContainersConfig` (`@TestConfiguration` + `@ServiceConnection`). No manual container lifecycle code in specs.

### Non-Spring Integration Tests (`infrastructure` module)

- Tests that hit PostgreSQL directly (no Spring context) — jOOQ repositories, bulk loaders.
- Live in `src/test/groovy/` of the owning module.
- Extend `PostgresSpec` (in `korzeniowski.mateusz.dev.infrastructure`), which provides a `@Shared` container, Flyway migrations, and a `DSLContext`. No setup boilerplate in the spec itself.
- `PostgresSpec` is the one exception to the "no base classes" rule — it exists solely to eliminate identical `setupSpec`/`cleanupSpec` across DB-hitting specs in the same module.
- One container per spec class (via `@Shared`), not one per test method. Use `setup()` to truncate relevant tables between feature methods when tests write data.

---

## Code Style

- No blank line after opening `{`.
- One blank line before closing `}`.
- No single-letter or abbreviated variable names. Full descriptive names: loop index → `offset`, entity params → full noun (`agency`, `stopTime`).

---

## Agent Constraints

- NEVER execute git commands (commit, push, pull, etc.)
- NEVER run builds, tests, or CLI commands (gradle, java, etc.)
- NEVER run linters or formatters
- NEVER search for files or read files speculatively — if a file is needed and not in context, ask the user to add it
- NEVER read a whole file when only a section is needed — ask the user to provide the relevant part
- Do not re-read a file just edited — the tool tracks state
- When the user asks a question (naming, approach, design), answer in text only — do not modify any files as a side effect of answering. Only touch files when explicitly asked to implement, create, update, or fix something.

---

## Runtime Constraints

- **Heap budget:** 2–3 GB (`-Xmx2g`/`-Xmx3g`) on a 12 GB VPS shared with OS and CI.
- Do not hold large GTFS entity lists in Caffeine. Cache compact domain objects only.

---

## Out of Scope

Authentication, frontend, Docker, push notifications, historical analytics.
