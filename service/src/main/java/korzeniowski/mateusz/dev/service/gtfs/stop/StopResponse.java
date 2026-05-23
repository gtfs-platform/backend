package korzeniowski.mateusz.dev.service.gtfs.stop;

import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;

public record StopResponse(
        String id,
        String code,
        String name
) {
    public static StopResponse from(Stop stop) {
        return new StopResponse(
                stop.id().value(),
                stop.code(),
                stop.name()
        );
    }

}
