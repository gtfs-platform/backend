package korzeniowski.mateusz.dev.service.gtfs.route;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.domain.gtfs.route.Route;

public record RouteResponse(
        @Schema(description = "GTFS route ID")
        String id,

        @Schema(description = "Route short name, e.g. \"55A\"")
        String shortName,

        @Schema(description = "Route type name: TRAM or BUS")
        String type
) {
    public static RouteResponse from(Route route) {
        return new RouteResponse(
                route.id().value(),
                route.shortName(),
                route.type().name()
        );
    }
}
