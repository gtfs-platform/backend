# Roadmap

## Goal

Backend for checking public transit timetables in Łódź, built as a showcase of a working backend.

- **Core feature:** open a stop and see the next departures from now, with delays from GTFS-RT.
- **Favourite stops** stored on the backend, identified by an anonymous device ID at first (no login).
- **Later:** alerts, mobile app in Kotlin (Android Studio on Windows).
- **Out of scope:** trip planning, web frontend.

## Decisions

- Keep and refactor the existing project instead of a rewrite.
- Java 25 LTS without preview features. `StructuredTaskScope` is replaced by an executor on virtual threads.
- Modules are split by feature instead of by layer: Gradle projects `app` + `gtfs-db`, Spring Modulith modules inside `app`.
- Deployment to the VPS and fixing the GitLab Runner come later.

## Way of working

- One agent session at a time, in the main checkout, on the branch open in IntelliJ.
- Feature branches start from `develop`; `main` and `develop` are protected later and change only through merge requests.
- Tooling from the `mk-tools` marketplace: `/new-task:new-task`, `/commit:commit`, `secret-guard`.
- Commits are signed with an SSH key, without a `Co-Authored-By` trailer.

## Plan

1. **Finish the `real-time-parser` branch**
   - [x] Commit the current changes as WIP
   - [x] Replace `StructuredTaskScope` with a virtual-thread executor and remove `--enable-preview`
   - [ ] Fetch the three feeds in parallel, handling each feed's failure separately
   - [ ] Propagate a delay to the following stops of the trip by `stop_sequence`; fall back to the arrival delay
   - [ ] Scheduler with `fixedDelay`, parser test
2. **Tooling**
   - [ ] New, short CLAUDE.md describing the actual state, with agent permissions
   - [ ] `compose.yaml` instead of `start-db.sh`
3. **Quick fixes from the review**
   - [ ] 404 for an unknown stop in the departures endpoint
   - [ ] `maximumSize` for `departuresCache`
   - [ ] Time zone from configuration instead of hardcoded
   - [ ] INFO logs for the GTFS import
4. **Import rework**
   - [ ] Download and parse outside the transaction
   - [ ] Import that doesn't block reads (staging tables and swap)
   - [ ] Lower memory use
   - [ ] Cache refresh without an empty window
   - [ ] Import on startup when the database is empty
5. **Split modules by feature**
   - [x] `build-logic` convention plugins and `gradle/libs.versions.toml`
   - [x] `gtfs-db` project for migrations and jOOQ codegen
   - [x] `app` packaged by feature, verified by Spring Modulith and ArchUnit
6. **Departures from now**
   - [ ] Merge past-midnight trips from the previous service day
   - [ ] Apply RT delays
   - [ ] Stop grouping
7. **Favourites**
   - [ ] Anonymous device ID
   - [ ] Departures for several stops in one request
8. **Later**
   - [ ] Deployment to the VPS
   - [ ] Mobile app
   - [ ] Alerts and push notifications
   - [ ] Vehicle map

## Open questions

- Stop grouping: a group of poles with the same name, or a single pole?
- Plugin naming: merge `new-task` and `commit` into one `git` plugin (`/git:new-task`, `/git:commit`)?
- When to move `mpk-lodz-api` into the `gtfs-platform` folder?
- Move the password from `application-dev.yaml` to an environment variable as part of step 2?
