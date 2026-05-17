package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

public record ShapeEntity(
        String shapeId,
        Double shapePtLat,
        Double shapePtLon,
        Integer shapePtSequence,
        Double shapeDistTraveled
) {
}
