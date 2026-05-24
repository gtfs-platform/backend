package korzeniowski.mateusz.dev.service.gtfs.departure;

import korzeniowski.mateusz.dev.domain.gtfs.departure.Departure;
import korzeniowski.mateusz.dev.domain.gtfs.route.Route;

public record DepartureResponse(
        String tripId,
        String routeShortName,
        String routeType,
        String headsign,
        String departureTime
) {

    public static DepartureResponse from(Departure departure, Route route) {
        return new DepartureResponse(
                departure.tripId(),
                route != null ? route.shortName() : null,
                route != null ? route.type().name() : null,
                departure.headsign(),
                departure.departureTime().toString()
        );
    }

}
