package korzeniowski.mateusz.dev.app.gtfsimport.entity;

import java.time.Duration;

public record StopTimeEntity(
        String tripId,
        Duration arrivalTime,
        Duration departureTime,
        String stopId,
        Integer stopSequence,
        String stopHeadsign,
        Short pickupType,
        Short dropOffType,
        Double shapeDistTraveled,
        Short timepoint
) {
}
