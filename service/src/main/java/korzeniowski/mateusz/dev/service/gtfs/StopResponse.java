package korzeniowski.mateusz.dev.service.gtfs;

import korzeniowski.mateusz.dev.domain.gtfs.Stop;
import korzeniowski.mateusz.dev.domain.gtfs.WheelchairBoarding;

public record StopResponse(
        String id,
        String code,
        String name,
        double latitude,
        double longitude,
        WheelchairBoarding wheelchairBoarding
) {
    public static StopResponse from(Stop stop) {
        return new StopResponse(
                stop.id().value(),
                stop.code(),
                stop.name(),
                stop.latitude(),
                stop.longitude(),
                stop.wheelchairBoarding()
        );
    }

}
