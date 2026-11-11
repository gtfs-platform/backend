# GTFS feeds

Covers the `feed` (HTTP download), `gtfsimport` (static import) and `realtime` (GTFS-RT) modules.

## Static GTFS import

**Current implementation:**
- `download(path)` — unconditional GET, returns `DownloadedFile(bytes, etag, lastModified)`
- `downloadIfModified(path, etag, lastModified)` — HEAD first, compares ETag/Last-Modified, returns `Optional.empty()` if unchanged; not yet wired to the import service
- Import service uses `download()` + `feed_version` check to skip unchanged feeds
- On change: `TRUNCATE` all 9 tables + `COPY FROM STDIN` for each via PostgreSQL `CopyManager`
- `CopyManager` needs raw JDBC — accessed via `dsl.configuration().connectionProvider().acquire()`, the only place that bypasses jOOQ (jOOQ has no native COPY support)
- All entity lists held in RAM during parse (~400–500 MB peak); COPY streams via 64 KB pipe

**Planned:**
- Wire `downloadIfModified` into the import service, drop the `feed_version` check
- Per-file SHA-256 to detect which `.txt` files actually changed and skip unchanged tables

## GTFS-RT

- Three feeds (`trip_updates`, `vehicle_positions`, `alerts`) fetched in parallel on a virtual-thread executor; a failure of any feed fails the whole refresh
- Parsed from protobuf `FeedMessage` in the `realtime` module
