# GTFS Reference

## Data Sources

| Feed                    | Format        | Update cadence        |
|-------------------------|---------------|-----------------------|
| Static GTFS             | zip (5–25 MB) | Daily                 |
| `trip_updates.bin`      | Protobuf RT   | Polled every ~15–30 s |
| `vehicle_positions.bin` | Protobuf RT   | Polled every ~15–30 s |
| `alerts.bin`            | Protobuf RT   | Polled every ~15–30 s |

---

## Static GTFS Schema

**`agency.txt`** — `agency_id`, `agency_name`, `agency_url`, `agency_timezone`, `agency_lang`, `agency_phone`,
`agency_fare_url`, `agency_email`

**`routes.txt`** — `route_id`, `agency_id`, `route_short_name`, `route_long_name`, `route_desc`, `route_type`,
`route_url`, `route_color`, `route_text_color`, `route_sort_order`, `continuous_pickup`, `continuous_drop_off`

**`trips.txt`** — `route_id`, `service_id`, `trip_id`, `trip_headsign`, `trip_short_name`, `direction_id`, `block_id`,
`shape_id`, `wheelchair_accessible`, `bikes_allowed`

**`stop_times.txt`** — `trip_id`, `arrival_time`, `departure_time`, `stop_id`, `stop_sequence`, `stop_headsign`,
`pickup_type`, `drop_off_type`, `shape_dist_traveled`, `timepoint`

**`stops.txt`** — `stop_id`, `stop_code`, `stop_name`, `stop_desc`, `stop_lat`, `stop_lon`, `zone_id`, `stop_url`,
`location_type`, `parent_station`, `stop_timezone`, `wheelchair_boarding`

**`calendar.txt`** — `service_id`, `monday`, `tuesday`, `wednesday`, `thursday`, `friday`, `saturday`, `sunday`,
`start_date`, `end_date`

**`calendar_dates.txt`** — `service_id`, `date`, `exception_type`

**`shapes.txt`** — `shape_id`, `shape_pt_lat`, `shape_pt_lon`, `shape_pt_sequence`, `shape_dist_traveled`

**`feed_info.txt`** — `feed_publisher_name`, `feed_publisher_url`, `feed_lang`, `feed_start_date`, `feed_end_date`,
`feed_version`, `feed_contact_email`, `feed_contact_url`

---

## Why File Size Varies (5 MB → 25 MB)

GTFS static is a **complete snapshot** for the entire validity window (`feed_start_date` → `feed_end_date`). Size is
proportional to days covered, not number of routes.

- Polish agencies publish new timetables on fixed dates (September, December, school transitions). The new feed covers
  the next 3–6 months; the outgoing one may cover only days remaining.
- `stop_times.txt` is 60–80% of file size — each trip × each stop = one row.
- `shapes.txt` is second largest — lat/lon waypoints per route path.

---

## Which Data Is Active Today?

The DB holds the full validity period. Active trips for a given date are determined at query time by joining
`calendar` (weekday bits and date range) with `calendar_dates` (per-date overrides). `exception_type=1` adds a service on
a specific date; `exception_type=2` removes it. A `service_id` may appear only in `calendar_dates` with no `calendar`
row — it runs on exactly those listed dates.

---

## Import Strategy

- **Full replacement** on every changed feed: `TRUNCATE` all tables + `COPY FROM STDIN` via PostgreSQL `CopyManager`.
  Wrapped in one transaction — failed import rolls back, old data preserved.
- **Skip if unchanged**: compare `feed_version` from downloaded `feed_info.txt` against stored value. Equal → skip
  entirely.
- **Previous feeds are obsolete**: the new feed supersedes the old one entirely. No historical storage needed.

---

## Memory Profile

At 1.3 M stop_time rows, all entities list in RAM during parse peak at ~400–500 MB. COPY streams via
`PipedInputStream` (64 KB buffer) — no full CSV materialized. After `GtfsBulkLoader.replace()` returns, entity lists are
GC-eligible.

Do not cache raw entity lists in Caffeine. Cache compact domain objects only.
