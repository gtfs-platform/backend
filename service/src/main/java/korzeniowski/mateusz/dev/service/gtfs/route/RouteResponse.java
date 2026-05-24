package korzeniowski.mateusz.dev.service.gtfs.route;

import korzeniowski.mateusz.dev.domain.gtfs.route.Route;

public record RouteResponse(
        String id,
        String shortName,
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
