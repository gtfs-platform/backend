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
- Deployment to the VPS comes later.
- The `gtfs-platform` GitHub organization is split into repositories: `.github` (organization profile README), `docs` (the domain and the product: what and why), `ai-workspace` (agent rules and Claude Code config shared by all repositories), `backend` (this repository: how), `mobile`, `infra`. Locally they are cloned side by side in one workspace folder.
- The repository `mpk-lodz-api` is renamed to `backend`, a city-agnostic name; the application is `gtfs-api`, its database `gtfs` with the user `gtfs_user`, the convention plugins `gtfs.*`.
- The platform moves from GitLab to the GitHub organization `gtfs-platform`; `.gitlab-ci.yml` stays until CI moves to GitHub Actions.

## Way of working

- The agent works through this plan one item at a time, one pull request per item, as described in `CLAUDE.md` (Backlog Workflow). The agent merges its pull request once the pipeline is green.
- By default one agent session in the main checkout; parallel sessions each get their own worktree.
- Feature branches start from `develop`; `main` and `develop` change only through pull requests.
- Commits are signed with an SSH key, without AI attribution.

## Plan

1. **Finish the `real-time-parser` branch**
   - [x] Commit the current changes as WIP
   - [x] Replace `StructuredTaskScope` with a virtual-thread executor and remove `--enable-preview`
   - [ ] Fetch the three feeds in parallel, handling each feed's failure separately
   - [ ] Propagate a delay to the following stops of the trip by `stop_sequence`; fall back to the arrival delay
   - [ ] Scheduler with `fixedDelay`, parser test
2. **Tooling**
   - [ ] New, short CLAUDE.md describing the actual state, with agent permissions
   - [ ] Project skills and hooks in `.claude/`: a commit skill (split into commits, message convention) and a pull request skill replacing the steps written out in `CLAUDE.md`; hooks blocking direct pushes to `develop` and `main`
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
- Move the password from `application-dev.yaml` to an environment variable as part of step 2?
