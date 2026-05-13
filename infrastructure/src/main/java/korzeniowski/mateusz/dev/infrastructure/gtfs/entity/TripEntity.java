package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

public record TripEntity(
        String routeId,
        String serviceId,
        String tripId,
        String tripHeadsign,
        String tripShortName,
        Short directionId,
        String blockId,
        String shapeId,
        Short wheelchairAccessible,
        Short bikesAllowed
) {
}
