package korzeniowski.mateusz.dev.app.departure.domain;

import korzeniowski.mateusz.dev.app.route.domain.RouteId;

public record Departure(
        String tripId,
        RouteId routeId,
        String headsign,
        GtfsTime departureTime
) {
}
