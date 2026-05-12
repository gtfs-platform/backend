package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

public record StopEntity(
        String stopId,
        String stopCode,
        String stopName,
        String stopDesc,
        Double stopLat,
        Double stopLon,
        String zoneId,
        String stopUrl,
        Integer locationType,
        String parentStation,
        String stopTimezone,
        Integer wheelchairBoarding
) {
}
