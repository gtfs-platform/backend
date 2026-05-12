package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

import java.time.Duration;

public record StopTimeEntity(
        String tripId,
        Duration arrivalTime,
        Duration departureTime,
        String stopId,
        Integer stopSequence,
        String stopHeadsign,
        Integer pickupType,
        Integer dropOffType,
        Double shapeDistTraveled,
        Integer timepoint
) {
}
