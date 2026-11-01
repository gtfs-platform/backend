package korzeniowski.mateusz.dev.app.departure;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.app.departure.domain.Departure;
import korzeniowski.mateusz.dev.app.route.domain.Route;

public record DepartureResponse(
        @Schema(description = "GTFS trip ID") String tripId,
        @Schema(description = "Route short name, e.g. \"55A\"") String routeShortName,
        @Schema(description = "Route type name: TRAM or BUS") String routeType,
        @Schema(description = "Trip headsign (destination)") String headsign,
        @Schema(description = "Departure time in HH:mm:ss, may exceed 24:00:00 for after-midnight trips") String departureTime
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
