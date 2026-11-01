package korzeniowski.mateusz.dev.app.departure;

import korzeniowski.mateusz.dev.app.stop.domain.StopId;

import java.time.LocalDate;

public record DepartureCacheKey(
        StopId stopId,
        LocalDate date
) {
}
