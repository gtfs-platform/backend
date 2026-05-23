package korzeniowski.mateusz.dev.service.gtfs.stop;

import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;

import java.util.List;

public record StopDetailsResponse(
        String id,
        String code,
        String name,
        double latitude,
        double longitude,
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
