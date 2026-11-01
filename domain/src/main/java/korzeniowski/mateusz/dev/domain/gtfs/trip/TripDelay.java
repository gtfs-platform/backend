package korzeniowski.mateusz.dev.domain.gtfs.trip;

import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;

public record TripDelay(
        TripId tripId,
        StopId stopId,
        Integer delaySeconds
) {
}
