package korzeniowski.mateusz.dev.app.gtfs.route;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.service.gtfs.route.RouteFilter;

public record RouteFilterPayload(
        @Schema(description = "Filter by route short name (e.g. \"55A\")")
        String shortName,

        @Schema(description = "Filter by route type")
        RouteTypePayload type
) {
    public record RouteTypePayload(
            @Schema(description = "GTFS route type code: 0 = Tram, 3 = Bus")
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
