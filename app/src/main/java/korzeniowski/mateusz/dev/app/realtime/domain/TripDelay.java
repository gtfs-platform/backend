package korzeniowski.mateusz.dev.app.realtime.domain;

import korzeniowski.mateusz.dev.app.stop.domain.StopId;

public record TripDelay(
        TripId tripId,
        StopId stopId,
        Integer delaySeconds
) {
}
