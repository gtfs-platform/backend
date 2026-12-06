# Rebuild scope

Decided by the user on 2026-12-05, after reviewing the backend with the agent (#14). It replaces the plan of the former `docs/roadmap.md`.

## Decision

The backend is rebuilt in place: the application is kept and changed Task by Task, not rewritten.

**What stays**

- The stack and the layout: Gradle with convention plugins, `app` packaged by feature and checked by Spring Modulith and ArchUnit, jOOQ on Flyway migrations in `gtfs-db`, Spock on one shared PostgreSQL container.
- The cache. It was an experiment and it has holes, but it stays and is repaired.
- The existing endpoints, until #19 says what Release 1 needs.

**What changes**

| Area | Why | Tasks |
|---|---|---|
| Way of working | `CLAUDE.md` and the roadmap described the time before the platform rules; "Out of Scope" no longer held (Docker, who may call the API) | #9 |
| Several feeds (priority) | One feed is assumed everywhere: configuration, primary keys, the import that empties every table, the time zone. Release 2 adds Lublin; ids given to the app must stay unique and stable | #16, #17, #22, #23, #24, #25 |
| Robustness (priority) | One unknown code or one bad record takes down the whole feed, or leaves the application without stops and routes. An exception is not always the answer; a feed without live data is normal, not an error | #26, #27, #28 |
| Cache and import | No index beyond primary keys, a refresh with an empty window, a cache without a size limit, nothing served on a fresh start, reads blocked during an import, the whole feed held in memory | #18, #29, #30, #31, #32, #33 |
| Contract with `mobile` | No test calls the API; the spec exists only while the application runs; the API predates the app's needs | #10, #11, #12, #19, #34, #35 |
| Realtime | Nothing calls the refresh and nothing reads its result | #3, #4, #5, #8, with #28 |
| Agents | Research and review done the same way each time; the domain reviewer first | #20, #21, #40 |
| Lower priority, written down so it is not lost | Scaling with the number of feeds and switching feeds on and off, a timetable that runs out silently, stations, running locally with one command, linters | #15, #36, #37, #38, #39 |

**Order**

1. First: #9, #20, #21.
2. Research, in parallel: #16 (feed model), #17 (storage and versions), #18 (reads, cache, schedulers), #19 (endpoints).
3. Not waiting for any decision: #26, #27, #28, #30, #31, #33, #34 then #35, #12 then #11, #10.
4. After the decisions: #22, #23, #24, #25 (feeds), #29, #32 (cache and import), #6, #7, #8 (API).
5. Realtime: #3, #4, #5, then #8.
6. Lower priority: #15, #36, #37, #38, #39, #40.

This is the order as decided; what holds later is the status and priority of each Task on the [project](https://github.com/orgs/gtfs-platform/projects/1).

**Assumptions the Tasks rely on**

- One application serves several feeds, until #15 decides otherwise.
- The number of endpoints is not a cost: an endpoint per need is fine. What matters is that the model holds for more feeds and more modes.
- Rail and sources that are not GTFS (bike data) are not built now; the model must not prevent them.
- Traps found in the review are Tasks, small ones, so the history shows what was done about each.

## Why

- The stack and the module layout hold up: the problems found in the review sit in specific areas (one feed assumed, fragile import, an unrepaired cache, an untested API), and each is small enough to be one Task.
- Several feeds and robustness come first because Release 2 adds a second city, and because one bad record today can leave the app with no data at all.
- Research Tasks come before the Tasks that build on them, so the feed model, storage and endpoints are decided once rather than reworked.

## Rejected

- **A rewrite from scratch:** it would throw away a working stack and module boundaries to fix problems that are local to a few modules.
- **Following the former roadmap:** its plan was written before the platform rules and the mobile app; its open items are now Tasks (#3, #4, #5, #6, #25, #29, #30, #31, #32, #33, #38) or Features in the `docs` repository (stop grouping, favourites, alerts).
