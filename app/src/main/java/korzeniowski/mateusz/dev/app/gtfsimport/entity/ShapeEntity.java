package korzeniowski.mateusz.dev.app.gtfsimport.entity;

public record ShapeEntity(
        String shapeId,
        Double shapePtLat,
        Double shapePtLon,
        Integer shapePtSequence,
        Double shapeDistTraveled
) {
}
