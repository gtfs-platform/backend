# Domain Model

## Scope

Trams and buses only. No rail, metro, or ferry. In GTFS terms: `route_type` 0 (tram) and 3 (bus).
All other route types present in the feed are ignored at import time.

---

## Core Use Cases

- **Stop search** — find stops by name prefix
- **Route search** — find routes by short name (e.g. "5", "55A")
- **Departures** — list upcoming departures from a stop for a given date
- **Favourite stops** — user-side feature; backend provides stop lookup by id

---

## Stop

Maps to `stops.txt`. For tram/bus feeds all rows are flat stops (`location_type = 0`).
There is no station hierarchy (`parent_station` is unused) — every stop is a standalone boarding point.

Relevant fields:

| GTFS field            | Domain field          | Notes                                      |
|-----------------------|-----------------------|--------------------------------------------|
| `stop_id`             | `StopId id`           | Typed wrapper, never raw String            |
| `stop_code`           | `String code`         | Short human-readable code shown in the UI  |
| `stop_name`           | `String name`         | Full stop name                             |
| `stop_lat`            | `double latitude`     |                                            |
| `stop_lon`            | `double longitude`    |                                            |
| `wheelchair_boarding` | `WheelchairBoarding`  | 0=no info, 1=accessible, 2=not accessible  |

Dropped from domain:
- `location_type` — always 0 for tram/bus, not stored
- `parent_station` — station hierarchy does not exist in tram/bus feeds
- `stop_desc`, `zone_id`, `stop_url`, `stop_timezone` — not used

---

## Route

Maps to `routes.txt`. Filtered to `route_type` 0 and 3 only.

| GTFS field         | Domain field      | Notes                        |
|--------------------|-------------------|------------------------------|
| `route_id`         | `RouteId id`      |                              |
| `route_short_name` | `String shortName`| Line number shown to user    |
| `route_long_name`  | `String longName` | e.g. "Retkinia — Olechów"   |
| `route_type`       | `RouteType type`  | TRAM or BUS                  |

---

## Trip and Departures

A `Trip` ties a `Route` to a `service_id` (calendar validity) and a direction.
Departures at a stop are computed by joining `stop_times` → `trips` → filtered by active `service_id` for the requested date.

Active service resolution for a date:
1. Start with `calendar` rows where the weekday bit matches and date is within range.
2. Apply `calendar_dates` overrides: `exception_type=1` adds, `exception_type=2` removes.

This logic lives in the service layer, not the repository.

---

## WheelchairBoarding

```
NO_INFO        (0 or empty)
ACCESSIBLE     (1)
NOT_ACCESSIBLE (2)
```

Polish city feeds often leave this blank (`NO_INFO` for the majority of stops).
