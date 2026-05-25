package korzeniowski.mateusz.dev.infrastructure.config.cache;

import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;

import java.time.LocalDate;

public record DepartureCacheKey(
        StopId stopId,
        LocalDate date
) {
}
