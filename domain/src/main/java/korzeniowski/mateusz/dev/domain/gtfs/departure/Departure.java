package korzeniowski.mateusz.dev.domain.gtfs.departure;

import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.time.GtfsTime;

public record Departure(
        String tripId,
        RouteId routeId,
        String headsign,
        GtfsTime departureTime
) {
}
