package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

public record TripEntity(
        String routeId,
        String serviceId,
        String tripId,
        String tripHeadsign,
        String tripShortName,
        Integer directionId,
        String blockId,
        String shapeId,
        Integer wheelchairAccessible,
        Integer bikesAllowed
) {
}
