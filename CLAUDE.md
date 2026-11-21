# CLAUDE.md

Public transit app consuming GTFS (static) and GTFS-RT (realtime) feeds. Java 25 + Spring Boot 4 backend, mobile frontend (out of scope).

**Design goal:** City-agnostic — switching cities requires only config changes, not code changes.

For feature-level details see `docs/`.

---

## Platform

This repository is the backend of the `gtfs-platform` GitLab group. What is built and why (product, feature specs, product decisions) belongs in the group's `docs` repository; this repository holds the code and its technical docs — how it is done. Until `docs` exists, that content still lives here in `docs/roadmap.md`, `docs/domain.md` and `docs/gtfs.md`.

Everything written into the repository is in English: code, docs, file names, commit messages, merge requests.

---

## Stack

- **Language:** Java 25 (LTS), virtual threads enabled
- **Framework:** Spring Boot 4.x
- **Build:** Gradle multi-project (Kotlin DSL), version catalog in `gradle/libs.versions.toml`, convention plugins in `build-logic/`
- **Modularity:** Spring Modulith (module boundaries) + ArchUnit (domain purity), verified by tests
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
├── build-logic       # Convention plugins: mpk.java-, mpk.spring-, mpk.spock-conventions, mpk.jooq-codegen
├── gradle/libs.versions.toml
├── gtfs-db           # Flyway migrations + generated jOOQ DSL (korzeniowski.mateusz.dev.gtfsdb.jooq)
└── app               # The Spring Boot application, packaged by feature
```

`app` packages under `korzeniowski.mateusz.dev.app` — each direct sub-package is a Spring Modulith application module:

```
stop, route, departure   # read API: application service, filters, responses, repository ports
realtime                 # GTFS-RT parsing and refresh
gtfsimport               # GTFS static download, CSV parsing, bulk load, import state, scheduler
feed                     # HTTP download of GTFS feeds (RestClient, feed paths)
cache                    # Caffeine beans and cache warming
shared                   # exceptions, paging, sorting, Spring config, API error handling
```

Inside a module:
- base package — the module's API, usable by other modules
- `domain` — framework-free records and enums, exposed via `@NamedInterface("domain")`
- `web`, `persistence`, other sub-packages — internal to the module

**Dependency rules** (enforced by `ArchitectureSpec`):

- No cycles between modules.
- A module may use another module's base package and named interfaces only, never its internal sub-packages.
- `*.domain` packages depend on no framework (Spring, jOOQ, Jackson, Swagger, Lombok).
- Only `gtfs-db` generates jOOQ code; `app` depends on it.

---

## Core Architectural Decisions

**Domain is framework-free.** No Spring, no jOOQ, no Jackson in `*.domain` packages.

**No JPA.** jOOQ only. Generated DSL from the live Flyway schema.

**Cache is the read path.** GTFS data warmed into Caffeine on startup. Controllers never hit the DB at runtime — always via cache. RT data refreshed by a background scheduler into a short-TTL cache partition.

**Controllers are thin.** Validate input → call one service method → return DTO.

**Schedulers are dumb.** Each `@Scheduled` task lives in the feature module whose service it triggers — never in `shared`. The task itself only calls one method and returns; all logic stays in the service being called.

**No preview features.** Java 25 without `--enable-preview`. The three GTFS-RT feeds are fetched in parallel on a virtual-thread executor (`Executors.newVirtualThreadPerTaskExecutor()`).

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
- Package root: `korzeniowski.mateusz.dev.app.<feature>`, domain types in `korzeniowski.mateusz.dev.app.<feature>.domain`

---

## Lombok Conventions

- Lombok in Spring code only. Not in `*.domain` packages or `shared`.
- `@RequiredArgsConstructor` — preferred constructor injection.
- Never `@Data`, `@Value`, `@Builder` on domain objects — use records.
- `@Getter`/`@Setter` only on mutable `@ConfigurationProperties` beans.

---

## Gradle Conventions

- `gradle/libs.versions.toml` — single source of truth for all versions and aliases. Never hardcode versions in `build.gradle.kts`.
- Shared build configuration lives in `build-logic` convention plugins, never in a root `subprojects {}` block. The root project has no build script.
- Each project declares only its own direct dependencies.

---

## Configuration Conventions

- `application.yaml` — environment-agnostic defaults only. No datasource's, no secrets.
- `application-{profile}.yaml` — all environment-specific config. Profiles: `dev`, `test`, `prod`.
- Secrets never committed — use environment variables.

---

## Testing Conventions

### Source Layout

`app` has three source sets:
- `src/main/` — production code
- `src/test/groovy/` — all Spock specs: unit, DB, Spring context and architecture
- `src/testFixtures/groovy/` — shared fixtures (pre-built domain objects, factory methods, constants)

All specs run in one test JVM, so they share one PostgreSQL container (`PostgresTestContainer`).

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
- Provided by the `java-test-fixtures` Gradle plugin.
- Fixture classes are named `<ClassName>TestFixtures` (plural).
- For immutable records: expose `static final` constants named after what the data represents, never numbered (`TRAM_1_TO_HELENOWEK_AT_MANUFAKTURA`, `WEEKDAYS_REMOVED_ON_CHRISTMAS`, `DOWNLOADED_FILE_WITHOUT_CACHING_HEADERS`, not `STOP_TIME_1`). Records have no mutable state, so constants are safe to share across tests.
- Fixtures across classes describe one coherent sample feed (tram 1 Helenówek – Chocianowice, bus 50, stops Manufaktura / Piotrkowska Centrum / Łódź Fabryczna) and reference each other's ids, so they can be loaded together.
- For mutable objects: use factory methods with `tap` to return fresh instances per call.

### Shared PostgreSQL Container

- `PostgresTestContainer` (in `korzeniowski.mateusz.dev.app`, test source set) starts one migrated PostgreSQL per test JVM. Testcontainers' Ryuk removes it at JVM exit. No spec starts or stops a container itself.

### Spring Integration Tests

- Full Spring context via `@SpringBootTest` + `@Import(TestContainersConfig)`.
- `TestContainersConfig` exposes `PostgresTestContainer.INSTANCE` as an `@ServiceConnection` bean with `destroyMethod = ""`, so closing a context never stops the shared container.

### Non-Spring Integration Tests

- Tests that hit PostgreSQL directly (no Spring context) — jOOQ repositories, bulk loaders.
- Extend `PostgresSpec` (in `korzeniowski.mateusz.dev.app`), which provides a `DSLContext` on the shared container. No setup boilerplate in the spec itself.
- `PostgresSpec` is the one exception to the "no base classes" rule — it exists solely to eliminate identical `setupSpec`/`cleanupSpec` across DB-hitting specs.
- The database is shared by all specs, so use `setup()` to truncate the tables a spec writes to.

### Architecture Tests

- `ArchitectureSpec` runs Spring Modulith `verify()` (no module cycles, no access to another module's internal packages) and an ArchUnit rule keeping `*.domain` packages framework-free.

---

## Code Style

- No blank line after opening `{`.
- One blank line before closing `}`.
- No single-letter or abbreviated variable names. Full descriptive names: loop index → `offset`, entity params → full noun (`agency`, `stopTime`).

---

## Agent Constraints

- Read and search the code freely; run builds, tests and other CLI commands to verify work.
- Read-only git commands (`status`, `diff`, `log`) are fine. Create branches, commit, push and open merge requests only when the user asks — a request to work on the backlog counts (see Backlog Workflow).
- Never merge a merge request and never push to `develop` or `main`: they change only when the user merges.
- History is rewritten only on your own task branch: rebasing it onto `develop` and pushing with `--force-with-lease` is fine.
- Never skip git hooks or commit signing (`--no-verify`, `--no-gpg-sign`), and never add AI attribution to commits or merge requests.
- One session works on one task branch. Sessions running in parallel each get their own git worktree under `.claude/worktrees/` (git-ignored); the default is a single session in the main checkout.
- `.claude/` holds project-shared Claude Code config that belongs in git: `skills/`, `agents/`, `commands/`, `hooks/` and `settings.json`. Commit it like any other change, when the user asks.
- Never commit what is local to one machine: `.claude/worktrees/` and `.claude/settings.local.json`.
- When the user asks a question (naming, approach, design), answer in text only — do not modify any files as a side effect of answering. Only touch files when explicitly asked to implement, create, update, or fix something.

---

## Backlog Workflow

The backlog is the **Plan** section of `docs/roadmap.md`. Each unchecked `- [ ]` item is one task, delivered as one merge request into `develop`; items are done in the order they appear. When the user asks to work on the backlog ("take the next task", "work through the roadmap"), that request is the go-ahead to create a branch, commit, push and open a merge request for that one task.

**Picking a task**
- Take the first unchecked item. A task that builds on an open merge request waits until it is merged; tell the user which merge request waits for them.
- Items marked as waiting for a decision are not ready: ask the user the question and stop.
- If what "done" means is unclear from the item, ask before writing code, not after.

**Delivering it**
1. Branch from the fresh `origin/develop`, named after the task in kebab-case (`real-time-parser`, `departures`).
2. Implement it within the item's scope. Anything else noticed on the way is not fixed here: add it to the roadmap as a new item, or mention it in the merge request.
3. `./gradlew check` passes locally.
4. Commit in the repository's convention, `<branch> | <scope>: <summary>` (`departures | app: add endpoint for departures per stop`). The last commit ticks the item in `docs/roadmap.md`; the tick reaches `develop` only when the user merges, so a checked item on `develop` always means merged.
5. Push the branch and open a merge request into `develop` through the GitLab MCP tools. Wait for a green pipeline and fix failures. The description says what was done, how it was verified, and what the user should look at.
6. Stop and report the merge request link. **The user merges.**

Review comments are addressed in new commits on the same branch, with a reply in each discussion. When `develop` moves and the merge request conflicts, rebase onto `origin/develop`, run `./gradlew check` again and push with `--force-with-lease`; if the conflict is about behaviour, not text, ask the user.

**Stop and ask the user** when the task needs a decision that is theirs (API shape, naming visible to clients, a new dependency, a change to these rules), when tests or CI stay red after a few honest attempts, or when the task turns out much larger than the item suggests — then propose how to split it.

**Planned, not in place yet.** Until this section says otherwise, it is one task per request and the user merges.
- Feature specs in the `docs` repository replace roadmap items; their acceptance criteria map one-to-one to Spock feature method names.
- A reviewer agent — a separate session with fresh context — reviews each merge request against the spec and comments in it; the implementing agent addresses the comments, for a few rounds at most.
- Merge requests are merged one at a time; the rest rebase onto the new `develop`. Later the agent merges on its own once CI and review are green.
- Which agent runs when is decided by a deterministic script or CI job, not by an agent.

---

## Runtime Constraints

- **Heap budget:** 2–3 GB (`-Xmx2g`/`-Xmx3g`) on a 12 GB VPS shared with OS and CI.
- Do not hold large GTFS entity lists in Caffeine. Cache compact domain objects only.

---

## Out of Scope

Authentication, frontend, Docker, push notifications, historical analytics.
