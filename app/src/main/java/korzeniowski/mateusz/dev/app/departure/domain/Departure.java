package korzeniowski.mateusz.dev.app.departure.domain;

import korzeniowski.mateusz.dev.app.route.domain.RouteId;
import korzeniowski.mateusz.dev.app.departure.domain.GtfsTime;

public record Departure(
        String tripId,
        RouteId routeId,
        String headsign,
        GtfsTime departureTime
) {
}
