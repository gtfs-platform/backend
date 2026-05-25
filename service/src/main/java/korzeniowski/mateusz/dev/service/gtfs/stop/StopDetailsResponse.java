package korzeniowski.mateusz.dev.service.gtfs.stop;

import io.swagger.v3.oas.annotations.media.Schema;
import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;

import java.util.List;

public record StopDetailsResponse(
        @Schema(description = "GTFS stop ID")
        String id,

        @Schema(description = "Short stop code displayed at the stop") String code,

        @Schema(description = "Full stop name")
        String name,

        @Schema(description = "Stop latitude (WGS 84)")
        double latitude,

        @Schema(description = "Stop longitude (WGS 84)")
        double longitude,

        @Schema(description = "Route short names serving this stop")
        List<String> routes
) {
    public static StopDetailsResponse from(Stop stop, List<String> routeIds) {
        return new StopDetailsResponse(
                stop.id().value(),
                stop.code(),
                stop.name(),
                stop.latitude(),
                stop.longitude(),
                routeIds
        );
    }
}
