package korzeniowski.mateusz.dev.app.gtfs.route;

import korzeniowski.mateusz.dev.service.gtfs.route.RouteFilter;

public record RouteFilterPayload(
        String shortName,
        RouteTypePayload type
) {
    public record RouteTypePayload(
            Integer value
    ) {
    }

    public RouteFilter toFilter() {
        return new RouteFilter(
                shortName,
                type == null ? null : type.value()
        );
    }
}
