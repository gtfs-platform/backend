# external-service

## Static GTFS import

- `HEAD` request first — skip download if `ETag` / `Last-Modified` unchanged
- No headers fallback — download ZIP, compare `SHA-256` of full ZIP
- Unpack ZIP streaming — compute `SHA-256` per TXT file, only process changed files
- Changed a file → `TRUNCATE` + PostgreSQL `COPY FROM STDIN` via `CopyManager`
- `CopyManager` requires raw JDBC — accessed through `dslContext.connection(conn -> ...)`, the only place in the project that bypasses jOOQ directly (jOOQ has no native `COPY` support)
- Return type: `byte[]` unzipped TXT files are streamed directly into `CopyManager` in `infrastructure` — no intermediate buffering

## GTFS-RT

- Three feeds (`trip_updates`, `vehicle_positions`, `alerts`) fetched in parallel via `StructuredTaskScope.ShutdownOnFailure`
- Return parsed `FeedMessage` (protobuf) to `service`
